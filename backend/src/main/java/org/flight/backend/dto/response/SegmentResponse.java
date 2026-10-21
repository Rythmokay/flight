package org.flight.backend.dto.response;

import org.flight.backend.model.enums.CabinClass;
import org.flight.backend.model.enums.FareFamily;
import org.flight.backend.model.enums.SegmentDirection;

import java.time.Instant;

public record SegmentResponse(
        Long segmentId,
        int sequence,
        SegmentDirection direction,
        FlightSummary flight,
        FareFamily fareFamily,
        String fareName,
        CabinClass cabin,
        String bookingClass,
        FareRulesResponse rules,
        Instant checkInOpensAt,
        Instant checkInClosesAt
) {
}
