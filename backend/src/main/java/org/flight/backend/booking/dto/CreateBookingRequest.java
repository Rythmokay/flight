package org.flight.backend.booking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.flight.backend.booking.model.TripType;

import java.util.List;

public record CreateBookingRequest(
        @NotNull TripType tripType,
        /** Selected fare ids, outbound first. */
        @NotEmpty @Size(max = 2) List<@NotNull Long> fareIds,
        @NotEmpty(message = "Add at least one passenger") @Size(max = 18) List<@Valid PassengerRequest> passengers,
        @NotNull @Valid ContactDetails contact
) {
}
