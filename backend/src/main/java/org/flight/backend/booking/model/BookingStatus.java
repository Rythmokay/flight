package org.flight.backend.booking.model;

public enum BookingStatus {
    /** Seats are held but the booking has not been paid for and ticketed. */
    HELD,
    /** Payment received and e-tickets issued. */
    CONFIRMED,
    /** Cancelled by the customer after ticketing. */
    CANCELLED,
    /** Hold lapsed without payment; inventory released. */
    EXPIRED
}
