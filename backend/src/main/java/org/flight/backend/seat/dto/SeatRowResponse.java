package org.flight.backend.seat.dto;

import java.util.List;

public record SeatRowResponse(int row, boolean exitRow, List<SeatResponse> seats) {
}
