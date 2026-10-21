package org.flight.backend.seat;

public record SeatDefinition(String seatNumber, int row, char letter, SeatType type, SeatPosition position,
                             boolean exitRow) {
}
