package marketplace;

import java.io.IOException;

public final class MarketplaceExperimentServiceTest {
    public static void main(String[] args) throws Exception {
        MarketplaceExperimentService service = new MarketplaceExperimentService(new StubClient(), "checkout-v2");
        var handoff = service.prepareHandoff("buyer-7",
                new MarketplaceExperimentService.SellerAsset("SKU-1", "seller-1"),
                new MarketplaceExperimentService.BuyerUpdate("order-4", "buyer-7", "paid"));
        if (!handoff.bucket().equals("treatment") || !handoff.route().equals("reviewed-checkout") || !handoff.userResolved()) {
            throw new AssertionError("treatment assignment must use the reviewed checkout route");
        }
        System.out.println("business decision test passed");
    }

    private static final class StubClient extends InfraiClient {
        StubClient() { super("test-key"); }
        @Override public String getValue(String key, String userId) { return "treatment"; }
        @Override public String getUser(String userId) { return "{\"ok\":true,\"data\":{\"id\":\"" + userId + "\"}}"; }
    }
}
