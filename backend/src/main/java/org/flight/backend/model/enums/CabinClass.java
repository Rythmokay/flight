package org.flight.backend.model.enums;

/** The two cabins on our aircraft. */
public enum CabinClass {

    ECONOMY("Economy"),
    BUSINESS("Business");

    /** The name shown to customers. */
    private final String displayName;

    CabinClass(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
