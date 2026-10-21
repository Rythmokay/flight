package org.flight.backend.flight.dto;

import org.flight.backend.flight.model.FlightStatus;

import java.time.LocalDateTime;

public record FlightStatusResponse(
        FlightSummary flight,
        FlightStatus status,
        LocalDateTime estimatedDepartureLocal,
        int delayMinutes,
        String remarks
) {
}
