package org.flight.backend.dto.request;

import org.flight.backend.model.enums.PaymentMethod;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PaymentRequest(
        @NotNull(message = "Select a payment method") PaymentMethod method,
        @Valid CardDetails card,
        @Pattern(regexp = "^[a-zA-Z0-9.\\-_]{2,256}@[a-zA-Z]{2,64}$", message = "Enter a valid UPI ID, e.g. name@bank")
        String upiId,
        String bankCode,
        @AssertTrue(message = "Please accept the fare rules and Conditions of Carriage") boolean acceptFareRules
) {
}
