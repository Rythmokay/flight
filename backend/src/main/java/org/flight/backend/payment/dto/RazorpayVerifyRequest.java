package org.flight.backend.payment.dto;

import jakarta.validation.constraints.NotBlank;

/** The values Razorpay Checkout passes to its success handler. */
public record RazorpayVerifyRequest(
        @NotBlank String razorpayOrderId,
        @NotBlank String razorpayPaymentId,
        @NotBlank String razorpaySignature
) {
}
