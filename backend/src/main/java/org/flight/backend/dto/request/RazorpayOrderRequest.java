package org.flight.backend.dto.request;

import jakarta.validation.constraints.AssertTrue;

public record RazorpayOrderRequest(
        @AssertTrue(message = "Please accept the fare rules and Conditions of Carriage") boolean acceptFareRules
) {
}
