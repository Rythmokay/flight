package org.flight.backend.checkin.dto;

import org.flight.backend.flight.dto.FlightSummary;

import java.time.Instant;
import java.util.List;

public record CheckInSegment(
        Long segmentId,
        FlightSummary flight,
        String fareName,
        Instant opensAt,
        Instant closesAt,
        boolean open,
        String message,
        List<CheckInPassenger> passengers
) {
}
