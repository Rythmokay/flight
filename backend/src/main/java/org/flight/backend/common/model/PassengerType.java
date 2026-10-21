package org.flight.backend.common.model;

/**
 * IATA passenger type codes. Age is determined on the date of travel.
 */
public enum PassengerType {
    /** Adult, 12 years and above. */
    ADT("Adult", 12, 150),
    /** Child, 2 to 11 years. */
    CHD("Child", 2, 11),
    /** Infant without seat, under 2 years, travelling on an adult's lap. */
    INF("Infant", 0, 1);

    private final String displayName;
    private final int minAge;
    private final int maxAge;

    PassengerType(String displayName, int minAge, int maxAge) {
        this.displayName = displayName;
        this.minAge = minAge;
        this.maxAge = maxAge;
    }

    public boolean acceptsAge(int age) {
        return age >= minAge && age <= maxAge;
    }

    public boolean occupiesSeat() {
        return this != INF;
    }

    public String getDisplayName() {
        return displayName;
    }
}
