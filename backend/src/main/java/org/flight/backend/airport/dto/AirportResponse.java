package org.flight.backend.airport.dto;

import org.flight.backend.airport.Airport;

public record AirportResponse(
        String iataCode,
        String icaoCode,
        String name,
        String city,
        String country,
        String countryCode,
        String timezone
) {

    public static AirportResponse from(Airport airport) {
        return new AirportResponse(airport.getIataCode(), airport.getIcaoCode(), airport.getName(),
                airport.getCity(), airport.getCountry(), airport.getCountryCode(), airport.getTimezone());
    }
}
