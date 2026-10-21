package org.flight.backend.dto.response;

/** What the customer is currently allowed to do with the booking. */
public record BookingActions(boolean canPay, boolean canSelectSeats, boolean canCancel, boolean canCheckIn) {
}
