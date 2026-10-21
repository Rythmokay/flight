package org.flight.backend.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.flight.backend.flight.model.FlightStatus;

public record UpdateFlightRequest(
        @NotNull FlightStatus status,
        @Min(0) @Max(1440) Integer delayMinutes,
        @Pattern(regexp = "^[A-Z0-9]{1,6}$", message = "Gate must be letters and numbers only") String gate
) {
}
