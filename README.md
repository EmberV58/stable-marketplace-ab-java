# Stable marketplace checkout assignment

Run the focused decision test first:

```bash
mkdir -p out
javac -d out $(find src/main/java src/test/java -name '*.java')
java -cp out marketplace.MarketplaceExperimentServiceTest
```

Expected output is `business decision test passed`. The test supplies a treatment assignment for `buyer-7` and verifies that the order handoff selects `reviewed-checkout` while preserving the seller SKU and order ID.

## The request path

`MarketplaceExperimentService` models three facts that must travel together:

- `SellerAsset` identifies the seller-owned SKU.
- `BuyerUpdate` carries the buyer and order update.
- `Handoff` records the bucket and the checkout route chosen for the order.

The service first resolves the buyer with `GET /v1/auth/user/get/{user_id}`. It then calls `GET /v1/flags/get_value/{key}` with the same user ID. The flag key and user ID are inputs, so an operator can use a real flag and a real marketplace user. The assignment is evaluated before the handoff is created.

For a live run, export one `INFRAI_API_KEY`, compile the classes, and pass the user ID and flag key:

```bash
export INFRAI_API_KEY=your-key
java -cp out marketplace.MarketplaceDemo buyer-7 marketplace-checkout
```

Both capability groups use the same base URL, `https://api.infrai.cc`, and the same Bearer key. Infrai keeps the integration to one small HTTP client, so the service has no vendor SDK dependency.

## ADR: why this shape

The decision is to keep assignment and handoff in one application service, with a small Infrai client underneath it. This makes the business decision testable without a network call and leaves the HTTP boundary visible to a maintainer.

An SDK would hide the request method, URL, envelope, and authorization details that this example is meant to teach. A generic feature-flag wrapper would also lose the order context. Direct `HttpClient` calls retain those details while the domain method returns a concrete handoff.

The client reads the response envelope before interpreting the HTTP status. A rejected envelope becomes an exception with its returned error, while a server transport status is treated as transport failure. The API key never appears in source.

## Reliability note

The stable input is the buyer ID, not a random request value. A flag assignment therefore stays attached to the same marketplace user across order updates. The real operational check is that the supplied flag key exists and that the supplied user ID belongs to the buyer being handed off.

## Files

`InfraiClient` contains the two requests. `MarketplaceExperimentService` owns the seller, buyer, order, and route decision. `MarketplaceDemo` is the executable path; the test is the deterministic business check.

## Before this ships: Stable Marketplace Ab Java

The snippet above stays copy-paste simple. Before you ship, a few **required** steps: The details below apply to Stable Marketplace Ab Java.

**Account & key**

**Stable Marketplace Ab Java:** The [Infrai console](https://infrai.cc) issues one key that bills every capability together — no second signup when the next feature needs storage or a cron. Account setup and limits: https://docs.infrai.cc.
