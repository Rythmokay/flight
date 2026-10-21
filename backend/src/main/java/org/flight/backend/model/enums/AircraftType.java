package org.flight.backend.model.enums;

import org.flight.backend.model.CabinLayout;

import java.util.Set;

/**
 * The aircraft in our fleet and how their seats are laid out.
 * <p>
 * Each cabin is described with {@code new CabinLayout(firstRow, lastRow, seatLetters, exitRows, preferredRows)}.
 * In the seat letters a "-" is an aisle, so "ABC-DEF" means three seats, an aisle, then three seats.
 */
public enum AircraftType {

    A320NEO("Airbus A320neo", "32N",
            // Business: rows 1-2, 2 seats + aisle + 2 seats
            new CabinLayout(1, 2, "AC-DF", Set.of(), Set.of()),
            // Economy: rows 3-30, exit rows 12 and 13, preferred rows 4-7
            new CabinLayout(3, 30, "ABC-DEF", Set.of(12, 13), Set.of(4, 5, 6, 7))),

    A321NEO("Airbus A321neo", "32Q",
            new CabinLayout(1, 3, "AC-DF", Set.of(), Set.of()),
            new CabinLayout(4, 34, "ABC-DEF", Set.of(11, 25), Set.of(5, 6, 7, 8))),

    B737_MAX8("Boeing 737 MAX 8", "7M8",
            new CabinLayout(1, 3, "AC-DF", Set.of(), Set.of()),
            new CabinLayout(4, 30, "ABC-DEF", Set.of(15, 16), Set.of(5, 6, 7, 8))),

    /** Our only wide-body (two-aisle) aircraft, used on long international flights. */
    B787_9("Boeing 787-9 Dreamliner", "789",
            new CabinLayout(1, 7, "A-DG-K", Set.of(), Set.of()),
            new CabinLayout(10, 38, "ABC-DEF-GHK", Set.of(10, 24), Set.of(11, 12, 13, 14)));

    private final String displayName;
    /** Short aircraft code used by airlines (for example "32N" for the A320neo). */
    private final String iataCode;
    private final CabinLayout businessCabin;
    private final CabinLayout economyCabin;

    AircraftType(String displayName, String iataCode, CabinLayout businessCabin, CabinLayout economyCabin) {
        this.displayName = displayName;
        this.iataCode = iataCode;
        this.businessCabin = businessCabin;
        this.economyCabin = economyCabin;
    }

    /** Returns the seat layout of the Business or Economy cabin. */
    public CabinLayout layoutFor(CabinClass cabin) {
        if (cabin == CabinClass.BUSINESS) {
            return businessCabin;
        }
        return economyCabin;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIataCode() {
        return iataCode;
    }

    /** Wide-body aircraft have two aisles and take longer to board. */
    public boolean isWideBody() {
        return this == B787_9;
    }
}
