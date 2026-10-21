package org.flight.backend.dto.response;

import java.util.List;

public record SeatRowResponse(int row, boolean exitRow, List<SeatResponse> seats) {
}
