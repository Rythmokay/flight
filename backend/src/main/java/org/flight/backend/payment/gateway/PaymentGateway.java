package org.flight.backend.payment.gateway;

import java.math.BigDecimal;

/**
 * Abstraction over the acquiring payment provider. Swap the implementation to
 * integrate a real processor (Razorpay, Stripe, Adyen, ...).
 */
public interface PaymentGateway {

    GatewayResult charge(ChargeRequest request);

    GatewayResult refund(String transactionReference, BigDecimal amount);
}
