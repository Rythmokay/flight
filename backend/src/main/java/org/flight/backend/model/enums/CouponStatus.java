package org.flight.backend.model.enums;

/**
 * Status of one flight on an e-ticket. Airlines call each flight on a ticket a "coupon":
 * a round trip ticket has two coupons, one per flight.
 */
public enum CouponStatus {

    /** The ticket is not issued yet (the booking is still on hold). */
    PENDING,

    /** Issued and ready to fly. */
    OPEN,

    /** The passenger has checked in for this flight. */
    CHECKED_IN,

    /** The passenger has boarded the aircraft. */
    BOARDED,

    /** The booking was cancelled and the money returned. */
    REFUNDED,

    /** No longer valid (for example, the hold expired). */
    VOID
}
