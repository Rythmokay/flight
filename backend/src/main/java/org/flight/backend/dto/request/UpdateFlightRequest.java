package org.flight.backend.dto.request;

import org.flight.backend.model.enums.FlightStatus;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UpdateFlightRequest(
        @NotNull FlightStatus status,
        @Min(0) @Max(1440) Integer delayMinutes,
        @Pattern(regexp = "^[A-Z0-9]{1,6}$", message = "Gate must be letters and numbers only") String gate
) {
}
