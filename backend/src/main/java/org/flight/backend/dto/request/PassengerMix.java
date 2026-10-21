package org.flight.backend.dto.request;

import org.flight.backend.model.enums.PassengerType;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PassengerMix(
        @Min(value = 1, message = "At least one adult is required") @Max(9) int adults,
        @Min(0) @Max(8) int children,
        @Min(0) @Max(9) int infants
) {

    public int seatedPassengers() {
        return adults + children;
    }

    public int total() {
        return adults + children + infants;
    }

    public int count(PassengerType type) {
        return switch (type) {
            case ADT -> adults;
            case CHD -> children;
            case INF -> infants;
        };
    }
}
