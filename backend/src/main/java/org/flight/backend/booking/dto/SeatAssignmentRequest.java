package org.flight.backend.booking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record SeatAssignmentRequest(@NotEmpty List<@Valid Assignment> assignments) {

    public record Assignment(
            @NotNull Long passengerId,
            @NotNull Long segmentId,
            /** Seat number such as 14C; null removes the current assignment. */
            @Pattern(regexp = "^\\d{1,2}[A-K]$", message = "Invalid seat number") String seatNumber
    ) {
    }
}
