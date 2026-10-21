package org.flight.backend.payment.gateway;

import org.flight.backend.payment.PaymentMethod;

import java.math.BigDecimal;

public record ChargeRequest(String merchantReference, PaymentMethod method, String instrumentToken,
                            BigDecimal amount, String currency) {
}
