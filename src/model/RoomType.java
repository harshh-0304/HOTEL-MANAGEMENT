package model;

/**
 * Enumeration representing distinct room tiers with capacity and price multipliers.
 */
public enum RoomType {
    STANDARD("Standard Room", 1.0, 2, "Queen Bed, Wi-Fi, Work Desk, En-suite Shower"),
    DELUXE("Deluxe Room", 1.4, 3, "King Bed, City View, Wi-Fi, Mini-bar, Smart TV"),
    SUITE("Executive Suite", 2.0, 4, "Living Area, Balcony, Jacuzzi, Free Breakfast, Lounge Access"),
    PRESIDENTIAL("Presidential Suite", 3.5, 6, "Panoramic View, Private Butler, Dining Room, Spa Access, Chauffeur");

    private final String displayName;
    private final double rateMultiplier;
    private final int maxGuests;
    private final String amenities;

    RoomType(String displayName, double rateMultiplier, int maxGuests, String amenities) {
        this.displayName = displayName;
        this.rateMultiplier = rateMultiplier;
        this.maxGuests = maxGuests;
        this.amenities = amenities;
    }

    public String getDisplayName() { return displayName; }
    public double getRateMultiplier() { return rateMultiplier; }
    public int getMaxGuests() { return maxGuests; }
    public String getAmenities() { return amenities; }

    public double calculateRate(double baseRate) {
        return Math.round(baseRate * rateMultiplier * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return String.format("%s (%.1fx multiplier, max %d guests)", displayName, rateMultiplier, maxGuests);
    }
}
