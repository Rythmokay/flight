package org.flight.backend.payment.dto;

import org.flight.backend.booking.dto.BookingResponse;

public record PaymentResponse(boolean approved, String message, BookingResponse booking) {
}
