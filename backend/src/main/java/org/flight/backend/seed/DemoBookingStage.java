package org.flight.backend.seed;

/** How far along a demo booking should be when the demo data is created. */
enum DemoBookingStage {
    /** Seats held, awaiting payment. */
    HELD,
    /** The hold ran out without payment. */
    EXPIRED,
    /** Paid and ticketed, nothing else done yet. */
    TICKETED,
    /** Ticketed with seats chosen in advance. */
    TICKETED_WITH_SEATS,
    /** Ticketed and checked in for the first flight. */
    CHECKED_IN,
    /** All flights already operated. */
    FLOWN,
    /** Ticketed, then cancelled and refunded. */
    CANCELLED
}
