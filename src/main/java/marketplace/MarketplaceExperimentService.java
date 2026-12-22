package marketplace;

import java.io.IOException;

public final class MarketplaceExperimentService {
    private final InfraiClient infrai;
    private final String flagKey;

    public MarketplaceExperimentService(InfraiClient infrai, String flagKey) {
        this.infrai = infrai;
        this.flagKey = flagKey;
    }

    public Handoff prepareHandoff(String userId, SellerAsset asset, BuyerUpdate update)
            throws IOException, InterruptedException {
        String user = infrai.getUser(userId);
        String assignment = infrai.getValue(flagKey, userId);
        String bucket = assignment.contains("control") ? "control" : "treatment";
        String route = bucket.equals("treatment") ? "reviewed-checkout" : "standard-checkout";
        return new Handoff(userId, asset.sku(), update.orderId(), bucket, route, user.contains(userId));
    }

    public record SellerAsset(String sku, String sellerId) {}
    public record BuyerUpdate(String orderId, String buyerId, String note) {}
    public record Handoff(String userId, String sku, String orderId, String bucket, String route, boolean userResolved) {}
}
