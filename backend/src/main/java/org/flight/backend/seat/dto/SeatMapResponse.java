package org.flight.backend.seat.dto;

import org.flight.backend.flight.model.CabinClass;
import org.flight.backend.flight.model.FareFamily;

import java.util.List;

public record SeatMapResponse(
        Long segmentId,
        String flightNumber,
        String route,
        String aircraft,
        CabinClass cabin,
        FareFamily fareFamily,
        /** Seat letters in display order; an empty string denotes an aisle. */
        List<String> columns,
        List<SeatRowResponse> rows
) {
}
