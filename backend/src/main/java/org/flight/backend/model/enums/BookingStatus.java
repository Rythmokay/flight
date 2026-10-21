package org.flight.backend.model.enums;

/** Where a booking is in its life: held, paid, cancelled or expired. */
public enum BookingStatus {

    /** Seats are held, but the booking has not been paid for yet. */
    HELD,

    /** Paid for, and e-tickets have been issued. */
    CONFIRMED,

    /** The customer cancelled after paying. */
    CANCELLED,

    /** The hold ran out before payment, so the seats were released. */
    EXPIRED
}
