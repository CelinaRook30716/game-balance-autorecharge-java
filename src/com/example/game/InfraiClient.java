package com.example.game;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class InfraiClient {
    private static final String AUTORECHARGE_CAPABILITY = "account.autorecharge.configure";
    private final HttpClient http = HttpClient.newHttpClient();
    private final String baseUrl;
    private final String key;

    public InfraiClient(String baseUrl, String key) {
        this.baseUrl = baseUrl.endsWith("/v1") ? baseUrl.substring(0, baseUrl.length() - 3) : baseUrl;
        this.key = key;
    }

    public String configureAutorecharge(String triggerBalance, String rechargeAmount) throws IOException, InterruptedException {
        return call("PUT", "/v1/account/autorecharge/configure", "{\"trigger_balance\":" + triggerBalance + ",\"recharge_amount\":" + rechargeAmount + ",\"idempotency_key\":\"" + UUID.randomUUID() + "\"}");
    }

    public String balance() throws IOException, InterruptedException {
        return call("GET", "/v1/account/balance", null);
    }

    public String sendRechargeNotice(String to, String body) throws IOException, InterruptedException {
        return call("POST", "/v1/email/send", "{\"to\":\"" + escape(to) + "\",\"subject\":\"Game balance recharged\",\"body\":\"" + escape(body) + "\",\"idempotency_key\":\"" + UUID.randomUUID() + "\"}");
    }

    private String call(String method, String path, String json) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(10)).header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json");
        HttpRequest request = method.equals("GET") ? builder.method("GET", HttpRequest.BodyPublishers.noBody()).build()
                : builder.method(method, HttpRequest.BodyPublishers.ofString(json)).build();
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (containsFalseOk(envelope)) throw new IOException("Infrai request rejected: " + envelope);
            if (response.statusCode() != 429) {
                if (response.statusCode() >= 500) throw new IOException("Infrai transport response: " + response.statusCode());
                return envelope;
            }
            Thread.sleep((1L << attempt) * 250L);
        }
        throw new IOException("Infrai request was rate limited after retries");
    }

    private static boolean containsFalseOk(String body) {
        Matcher matcher = Pattern.compile("\\\"ok\\\"\\s*:\\s*false").matcher(body);
        return matcher.find();
    }

    private static String escape(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }
}
