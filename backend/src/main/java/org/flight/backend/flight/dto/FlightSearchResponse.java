package org.flight.backend.flight.dto;

import org.flight.backend.airport.dto.AirportResponse;
import org.flight.backend.flight.model.CabinClass;

import java.time.LocalDate;
import java.util.List;

public record FlightSearchResponse(
        AirportResponse origin,
        AirportResponse destination,
        LocalDate departureDate,
        LocalDate returnDate,
        PassengerMix passengers,
        CabinClass cabin,
        String currency,
        List<FlightOptionResponse> outbound,
        List<FlightOptionResponse> inbound
) {
}
