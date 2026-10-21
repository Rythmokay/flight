package org.flight.backend.dto.response;

import org.flight.backend.model.enums.FlightStatus;

import java.time.LocalDateTime;

public record FlightStatusResponse(
        FlightSummary flight,
        FlightStatus status,
        LocalDateTime estimatedDepartureLocal,
        int delayMinutes,
        String remarks
) {
}
