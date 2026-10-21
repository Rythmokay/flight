package org.flight.backend.checkin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CheckInRetrieveRequest(
        @NotBlank(message = "Enter your booking reference")
        @Pattern(regexp = "^[A-Za-z0-9]{6}$", message = "Booking reference is 6 letters and numbers") String pnr,
        @NotBlank(message = "Enter the passenger's last name") String lastName
) {
}
