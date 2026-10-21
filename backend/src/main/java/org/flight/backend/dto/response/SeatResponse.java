package org.flight.backend.dto.response;

import org.flight.backend.model.enums.SeatPosition;
import org.flight.backend.model.enums.SeatType;

import java.math.BigDecimal;

public record SeatResponse(
        String seatNumber,
        String letter,
        SeatType type,
        SeatPosition position,
        boolean exitRow,
        boolean available,
        BigDecimal price,
        /** Passenger in this booking currently holding the seat, if any. */
        Long assignedPassengerId
) {
}
