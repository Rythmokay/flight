package org.flight.backend.model.enums;

/** The result of a payment. */
public enum PaymentStatus {

    /** Checkout has started; we are waiting for the customer to finish paying. */
    PENDING,

    /** The money was received. */
    SUCCEEDED,

    /** The payment did not go through. */
    FAILED,

    /** All of the money was given back. */
    REFUNDED,

    /** Some of the money was given back (the rest was kept as a cancellation fee). */
    PARTIALLY_REFUNDED
}
