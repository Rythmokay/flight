package org.flight.backend.booking.model;

/** Special meal requests, identified by their IATA SSR codes. */
public enum MealPreference {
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
