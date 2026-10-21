package org.flight.backend.payment.dto;

import jakarta.validation.constraints.AssertTrue;

public record RazorpayOrderRequest(
        @AssertTrue(message = "Please accept the fare rules and Conditions of Carriage") boolean acceptFareRules
) {
}
