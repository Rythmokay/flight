package org.flight.backend.model.enums;

/** Which payment service handled the payment. */
public enum PaymentProvider {

    /** Fake payments for local development and tests. No real money moves. */
    SANDBOX,

    /** Razorpay, a real payment gateway (used in test mode while developing). */
    RAZORPAY
}
