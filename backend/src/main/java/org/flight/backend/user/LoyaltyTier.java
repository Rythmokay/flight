package org.flight.backend.user;

/** Altair Miles membership tiers, with the qualifying miles required for each. */
public enum LoyaltyTier {
    BLUE(0),
    SILVER(25_000),
    GOLD(50_000),
    PLATINUM(100_000);

    private final long qualifyingMiles;

    LoyaltyTier(long qualifyingMiles) {
        this.qualifyingMiles = qualifyingMiles;
    }

    public long getQualifyingMiles() {
        return qualifyingMiles;
    }

    public static LoyaltyTier forMiles(long miles) {
        LoyaltyTier result = BLUE;
        for (LoyaltyTier tier : values()) {
            if (miles >= tier.qualifyingMiles) {
                result = tier;
            }
        }
        return result;
    }
}
