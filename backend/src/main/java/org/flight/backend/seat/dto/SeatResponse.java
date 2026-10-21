package org.flight.backend.seat.dto;

import org.flight.backend.seat.SeatPosition;
import org.flight.backend.seat.SeatType;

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
