package org.flight.backend.dto.response;

import org.flight.backend.model.Airport;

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
