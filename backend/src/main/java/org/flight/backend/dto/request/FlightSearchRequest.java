package org.flight.backend.dto.request;

import org.flight.backend.model.enums.CabinClass;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record FlightSearchRequest(
        @NotBlank @Pattern(regexp = "^[A-Za-z]{3}$", message = "Select a departure airport") String origin,
        @NotBlank @Pattern(regexp = "^[A-Za-z]{3}$", message = "Select an arrival airport") String destination,
        @NotNull(message = "Select a departure date") LocalDate departureDate,
        LocalDate returnDate,
        @Min(1) @Max(9) Integer adults,
        @Min(0) @Max(8) Integer children,
        @Min(0) @Max(9) Integer infants,
        CabinClass cabin
) {

    public PassengerMix passengers() {
        return new PassengerMix(adults == null ? 1 : adults,
                children == null ? 0 : children,
                infants == null ? 0 : infants);
    }

    public CabinClass cabinOrDefault() {
        return cabin == null ? CabinClass.ECONOMY : cabin;
    }
}
