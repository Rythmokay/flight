package org.flight.backend.seed;

/** The point in the reservation lifecycle a generated demo booking is left at. */
enum DemoBookingStage {
    /** Seats held, awaiting payment. */
    HELD,
    /** Hold lapsed without payment. */
    EXPIRED,
    /** Paid and ticketed, nothing else done yet. */
    TICKETED,
    /** Ticketed with seats chosen in advance. */
    TICKETED_WITH_SEATS,
    /** Ticketed and checked in for the first flight. */
    CHECKED_IN,
    /** All flights already operated. */
    FLOWN,
    /** Ticketed then cancelled and refunded. */
    CANCELLED
}
