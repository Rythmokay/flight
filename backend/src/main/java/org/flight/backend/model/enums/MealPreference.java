package org.flight.backend.model.enums;

/**
 * Special meals a passenger can request. The 4-letter codes are the standard codes airlines use to
 * send the request to the catering team (called SSR codes, "special service request").
 */
public enum MealPreference {

    /** The normal meal. Nothing needs to be requested. */
    STANDARD(null, "Standard meal"),
    VGML("VGML", "Vegetarian vegan meal"),
    AVML("AVML", "Asian vegetarian meal"),
    VLML("VLML", "Vegetarian lacto-ovo meal"),
    MOML("MOML", "Muslim meal"),
    KSML("KSML", "Kosher meal"),
    DBML("DBML", "Diabetic meal"),
    GFML("GFML", "Gluten intolerant meal"),
    CHML("CHML", "Child meal"),
    BBML("BBML", "Baby meal");

    /** The airline code for this meal, or null for the standard meal. */
    private final String ssrCode;
    private final String description;

    MealPreference(String ssrCode, String description) {
        this.ssrCode = ssrCode;
        this.description = description;
    }

    public String getSsrCode() {
        return ssrCode;
    }

    public String getDescription() {
        return description;
    }
}
