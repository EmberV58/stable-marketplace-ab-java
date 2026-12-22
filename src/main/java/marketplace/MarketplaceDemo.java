package marketplace;

public final class MarketplaceDemo {
    private MarketplaceDemo() {}

    public static void main(String[] args) throws Exception {
        String userId = args.length > 0 ? args[0] : "user-id";
        String flagKey = args.length > 1 ? args[1] : "marketplace-checkout";
        MarketplaceExperimentService service = new MarketplaceExperimentService(
                new InfraiClient(System.getenv("INFRAI_API_KEY")), flagKey);
        var handoff = service.prepareHandoff(userId,
                new MarketplaceExperimentService.SellerAsset("SKU-1842", "seller-27"),
                new MarketplaceExperimentService.BuyerUpdate("order-901", userId, "address confirmed"));
        System.out.println(handoff);
    }
}
