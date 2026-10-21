package org.flight.backend.dto.response;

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
