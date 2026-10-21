package org.flight.backend.model.enums;

/** What a signed-in user is allowed to do. */
public enum Role {

    /** A normal customer: can book and manage their own trips. */
    CUSTOMER,

    /** Airline staff: can also see all bookings and update flights. */
    ADMIN
}
