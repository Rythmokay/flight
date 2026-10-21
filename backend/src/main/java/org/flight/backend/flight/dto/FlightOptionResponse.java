package org.flight.backend.flight.dto;

import java.math.BigDecimal;
import java.util.List;

public record FlightOptionResponse(
        FlightSummary flight,
        BigDecimal lowestAdultFare,
        List<FareOptionResponse> fares
) {
}
