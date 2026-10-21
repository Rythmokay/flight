package org.flight.backend.model.enums;

/**
 * Passenger types as airlines name them. The codes (ADT, CHD, INF) are the standard airline codes.
 * Ages are counted on the day of travel.
 */
public enum PassengerType {

    /** Adult: 12 years or older. */
    ADT("Adult", 12, 150),

    /** Child: 2 to 11 years old. Gets their own seat. */
    CHD("Child", 2, 11),

    /** Infant: under 2 years old. Sits on an adult's lap, so has no seat of their own. */
    INF("Infant", 0, 1);

    /** The name shown to customers. */
    private final String displayName;
    private final int minimumAge;
    private final int maximumAge;

    PassengerType(String displayName, int minimumAge, int maximumAge) {
        this.displayName = displayName;
        this.minimumAge = minimumAge;
        this.maximumAge = maximumAge;
    }

    /** Adults and children need a seat; infants sit on a lap. */
    public boolean occupiesSeat() {
        return this != INF;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getMinimumAge() {
        return minimumAge;
    }

    public int getMaximumAge() {
        return maximumAge;
    }
}
