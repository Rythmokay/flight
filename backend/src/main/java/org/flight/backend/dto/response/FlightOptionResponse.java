package org.flight.backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record FlightOptionResponse(
        FlightSummary flight,
        BigDecimal lowestAdultFare,
        List<FareOptionResponse> fares
) {
}
