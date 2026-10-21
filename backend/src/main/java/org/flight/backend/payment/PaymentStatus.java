package org.flight.backend.payment;

public enum PaymentStatus {
    /** Checkout started with the provider; awaiting the customer. */
    PENDING,
    SUCCEEDED, FAILED, REFUNDED, PARTIALLY_REFUNDED
}
