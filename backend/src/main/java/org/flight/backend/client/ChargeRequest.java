package org.flight.backend.client;

import org.flight.backend.model.enums.PaymentMethod;

import java.math.BigDecimal;

public record ChargeRequest(String merchantReference, PaymentMethod method, String instrumentToken,
                            BigDecimal amount, String currency) {
}
