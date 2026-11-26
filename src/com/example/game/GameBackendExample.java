package com.example.game;

import java.math.BigDecimal;

public final class GameBackendExample {
    public static void main(String[] args) throws Exception {
        BalancePolicy policy = new BalancePolicy(new BigDecimal("2.00"), new BigDecimal("10.00"));
        GameBackendService service = new GameBackendService(policy);
        GameModels.PlayerAsset asset = new GameModels.PlayerAsset("player-7", "asset-42", "painted shield");
        GameModels.LiveEvent event = new GameModels.LiveEvent("event-9", "player-7", "asset.created");
        BigDecimal balance = new BigDecimal("1.50");
        BalancePolicy.Decision decision = service.accept(asset, event, balance);
        System.out.println("decision=" + decision + ", moderation_items=" + service.moderationSize());
        String key = System.getenv("INFRAI_API_KEY");
        String base = System.getenv().getOrDefault("INFRAI_BASE_URL", "https://api.infrai.cc/v1");
        boolean live = "true".equalsIgnoreCase(System.getenv("RUN_INFRAI_LIVE"));
        if (live && key != null && !key.isBlank() && decision == BalancePolicy.Decision.RECHARGE) {
            String recipient = System.getenv("INFRAI_NOTIFICATION_TO");
            if (recipient == null || recipient.isBlank()) {
                throw new IllegalArgumentException("INFRAI_NOTIFICATION_TO is required for live runs");
            }
            InfraiClient infrai = new InfraiClient(base, key);
            System.out.println(infrai.balance());
            System.out.println(infrai.configureAutorecharge(policy.floor().toPlainString(), policy.rechargeAmount().toPlainString()));
            System.out.println(infrai.sendRechargeNotice(recipient, "The game balance crossed the reviewed floor."));
        }
    }
}
