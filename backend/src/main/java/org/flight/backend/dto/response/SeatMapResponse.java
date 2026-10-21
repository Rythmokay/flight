package org.flight.backend.dto.response;

import org.flight.backend.model.enums.CabinClass;
import org.flight.backend.model.enums.FareFamily;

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
