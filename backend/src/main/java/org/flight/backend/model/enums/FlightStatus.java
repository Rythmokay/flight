package org.flight.backend.model.enums;

/** What is happening with a flight today, shown on the flight status screen. */
public enum FlightStatus {

    /** Running to time. */
    SCHEDULED,

    /** Will leave later than planned. */
    DELAYED,

    /** Passengers are boarding at the gate. */
    BOARDING,

    /** Boarding has finished; no more passengers are accepted. */
    GATE_CLOSED,

    /** The aircraft has left the gate. */
    DEPARTED,

    /** The aircraft has arrived. */
    LANDED,

    /** The flight will not operate. */
    CANCELLED
}
