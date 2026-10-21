package org.flight.backend.model.enums;

/** Frequent flyer levels. A member reaches a level by collecting enough miles. */
public enum LoyaltyTier {

    BLUE(0),
    SILVER(25_000),
    GOLD(50_000),
    PLATINUM(100_000);

    /** Miles needed to reach this level. */
    private final long milesNeeded;

    LoyaltyTier(long milesNeeded) {
        this.milesNeeded = milesNeeded;
    }

    public long getMilesNeeded() {
        return milesNeeded;
    }

    /** Returns the highest level the member has enough miles for. */
    public static LoyaltyTier forMiles(long miles) {
        LoyaltyTier highestReached = BLUE;
        for (LoyaltyTier tier : values()) {
            if (miles >= tier.milesNeeded) {
                highestReached = tier;
            }
        }
        return highestReached;
    }
}
