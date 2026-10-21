package org.flight.backend.flight.model;

public enum CabinClass {
    ECONOMY("Economy", "Y"),
    BUSINESS("Business", "J");

    private final String displayName;
    /** Prime booking code used to identify the cabin. */
    private final String primeCode;

    CabinClass(String displayName, String primeCode) {
        this.displayName = displayName;
        this.primeCode = primeCode;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPrimeCode() {
        return primeCode;
    }
}
