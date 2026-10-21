package org.flight.backend.admin.dto;

import org.flight.backend.flight.dto.FlightSummary;
import org.flight.backend.flight.model.FlightStatus;

public record AdminFlightRow(
        FlightSummary flight,
        FlightStatus operationalStatus,
        int delayMinutes,
        int capacity,
        int seatsSold,
        int loadFactorPercent
) {
}
