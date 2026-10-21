package org.flight.backend.dto.response;

import org.flight.backend.model.enums.FlightStatus;

public record AdminFlightRow(
        FlightSummary flight,
        FlightStatus operationalStatus,
        int delayMinutes,
        int capacity,
        int seatsSold,
        int loadFactorPercent
) {
}
