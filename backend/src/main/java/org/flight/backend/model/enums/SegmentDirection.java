package org.flight.backend.model.enums;

/** Whether a flight in a booking is the way out or the way back. */
public enum SegmentDirection {

    /** The first flight, from the origin to the destination. */
    OUTBOUND,

    /** The return flight, back to the origin. */
    INBOUND
}
