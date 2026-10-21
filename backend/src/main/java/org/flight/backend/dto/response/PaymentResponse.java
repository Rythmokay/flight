package org.flight.backend.dto.response;

public record PaymentResponse(boolean approved, String message, BookingResponse booking) {
}
