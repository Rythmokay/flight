package org.flight.backend.dto.response;

import org.flight.backend.dto.request.PassengerMix;
import org.flight.backend.model.enums.CabinClass;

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
