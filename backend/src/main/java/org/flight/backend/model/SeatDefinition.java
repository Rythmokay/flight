package org.flight.backend.model;

import org.flight.backend.model.enums.SeatPosition;
import org.flight.backend.model.enums.SeatType;
public record SeatDefinition(String seatNumber, int row, char letter, SeatType type, SeatPosition position,
                             boolean exitRow) {
}
