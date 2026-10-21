package org.flight.backend.booking.dto;

import org.flight.backend.booking.model.SegmentDirection;
import org.flight.backend.flight.dto.FareRulesResponse;
import org.flight.backend.flight.dto.FlightSummary;
import org.flight.backend.flight.model.CabinClass;
import org.flight.backend.flight.model.FareFamily;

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
