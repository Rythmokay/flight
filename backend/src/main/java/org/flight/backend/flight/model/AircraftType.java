package org.flight.backend.flight.model;

import java.util.Set;

public enum AircraftType {

    A320NEO("Airbus A320neo", "32N",
            new CabinLayout(1, 2, "AC-DF", Set.of(), Set.of()),
            new CabinLayout(3, 30, "ABC-DEF", Set.of(12, 13), Set.of(4, 5, 6, 7))),

    A321NEO("Airbus A321neo", "32Q",
            new CabinLayout(1, 3, "AC-DF", Set.of(), Set.of()),
            new CabinLayout(4, 34, "ABC-DEF", Set.of(11, 25), Set.of(5, 6, 7, 8))),

    B737_MAX8("Boeing 737 MAX 8", "7M8",
            new CabinLayout(1, 3, "AC-DF", Set.of(), Set.of()),
            new CabinLayout(4, 30, "ABC-DEF", Set.of(15, 16), Set.of(5, 6, 7, 8))),

    B787_9("Boeing 787-9 Dreamliner", "789",
            new CabinLayout(1, 7, "A-DG-K", Set.of(), Set.of()),
            new CabinLayout(10, 38, "ABC-DEF-GHK", Set.of(10, 24), Set.of(11, 12, 13, 14)));

    private final String displayName;
    /** IATA aircraft type designator. */
    private final String iataCode;
    private final CabinLayout businessCabin;
    private final CabinLayout economyCabin;

    AircraftType(String displayName, String iataCode, CabinLayout businessCabin, CabinLayout economyCabin) {
        this.displayName = displayName;
        this.iataCode = iataCode;
        this.businessCabin = businessCabin;
        this.economyCabin = economyCabin;
    }

    public CabinLayout layoutFor(CabinClass cabin) {
        return cabin == CabinClass.BUSINESS ? businessCabin : economyCabin;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIataCode() {
        return iataCode;
    }

    public boolean isWideBody() {
        return this == B787_9;
    }
}
