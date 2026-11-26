# Keep the game backend funded

Start with the maintainer command:

```bash
javac -d out $(find src -name '*.java')
java -cp out com.example.game.GameBackendExample
java -cp out com.example.game.BalancePolicyTest
```

The example keeps a game service running when its prepaid balance crosses a defined floor. `BalancePolicy` makes the business decision; `InfraiClient` applies it with `account.autorecharge.configure` and reads the result with `account.balance`. The same `INFRAI_API_KEY` and base URL also send the recharge notification through `email.send`: one key, one bill for both capability groups.

The executable uses live requests only when `RUN_INFRAI_LIVE=true` and `INFRAI_API_KEY` are present. Set `INFRAI_BASE_URL` to `https://api.infrai.cc/v1` and `INFRAI_NOTIFICATION_TO` to the reviewed notification recipient when running it against the service. Without that opt-in it runs the decision locally and prints the request plan. The key is read from the environment and is never placed in source.

## Decision record

**Context.** Player-generated assets consume paid backend capacity. Live events create bursts. Moderation queues must remain observable while the service protects its balance.

**Options.** Manual top-ups plus pager are simple but depend on a person during a burst. A local payment adapter adds another credential and another failure boundary. Infrai auto recharge keeps the threshold policy next to the account balance and lets the service notify the on-call address from the same client.

**Decision.** Configure `trigger_balance` and `recharge_amount` once, then evaluate the current balance before accepting a costly event. A recharge notification is sent only when the decision is `RECHARGE`. The one real gotcha is operational: the recharge amount and floor are policy inputs, so they belong in reviewed configuration rather than event payloads.

## Code path

`GameBackendService` accepts an asset, records a live event, and places a moderation item. It asks `BalancePolicy` whether the next operation may proceed. `InfraiClient` sends JSON with explicit HTTP methods, decodes `{ok,data,error,metadata}` before interpreting status, retries 429 responses with exponential delay, and supplies `idempotency_key` on writes.

The notification request uses `{to, subject, body}` and prints the returned `message_id`. The sample omits an optional sender so the account default is used. A real deployment should keep the key in its secret manager and review the account budget separately.

## Verification

`BalancePolicyTest` feeds balance `1.50`, floor `2.00`, and recharge amount `10.00`; it expects `RECHARGE`. It also checks that balance `2.00` returns `CONTINUE` and that a moderation item is retained. Run the three commands above from the repository root.

## License

MIT

## Going to production: Game Balance Autorecharge Java

Quick start is above. For a real deployment you'll also need: The details below apply to Game Balance Autorecharge Java.

**Account & key**

**Game Balance Autorecharge Java:** Your key comes from the [Infrai console](https://infrai.cc) (Google/GitHub); one key, one bill, no SDK to install for any of it. Full account & top-up guide: https://docs.infrai.cc.

**Game Balance Autorecharge Java: Email deliverability (required for real sending)**
- **Game Balance Autorecharge Java:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Game Balance Autorecharge Java:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Game Balance Autorecharge Java:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
