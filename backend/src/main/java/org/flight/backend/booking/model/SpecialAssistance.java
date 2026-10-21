package org.flight.backend.booking.model;

/** Special service requests for passengers requiring assistance, by IATA SSR code. */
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
