package org.flight.backend.dto.response;

import org.flight.backend.model.enums.PaymentMethod;
import org.flight.backend.model.enums.PaymentStatus;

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
