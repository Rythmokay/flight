package org.flight.backend.booking.dto;

import org.flight.backend.payment.PaymentMethod;
import org.flight.backend.payment.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentSummary(
        PaymentMethod method,
        String instrument,
        String transactionReference,
        BigDecimal amount,
        PaymentStatus status,
        BigDecimal refundedAmount,
        Instant paidAt
) {
}
