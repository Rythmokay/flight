package org.flight.backend.payment;

/** Who processed the payment. */
public enum PaymentProvider {
    /** Built-in simulator used for local development and tests. */
    SANDBOX,
    RAZORPAY
}
