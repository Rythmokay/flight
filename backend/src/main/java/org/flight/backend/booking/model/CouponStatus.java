package org.flight.backend.booking.model;

/** Status of a flight coupon within an electronic ticket. */
public enum CouponStatus {
    /** Ticket not yet issued (booking on hold). */
    PENDING,
    /** Issued and available for travel. */
    OPEN,
    CHECKED_IN,
    BOARDED,
    REFUNDED,
    VOID
}
