package org.flight.backend.model.enums;

/** Help a passenger can ask for at the airport. The codes are the standard airline codes. */
public enum SpecialAssistance {

    NONE("No assistance required"),
    WCHR("Wheelchair - can climb steps, needs help over distances"),
    WCHS("Wheelchair - cannot climb steps"),
    WCHC("Wheelchair - completely immobile"),
    BLND("Visually impaired passenger"),
    DEAF("Hearing impaired passenger"),
    MAAS("Meet and assist");

    private final String description;

    SpecialAssistance(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
