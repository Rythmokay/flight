package org.flight.backend.booking.dto;

import org.flight.backend.booking.model.BookingStatus;
import org.flight.backend.booking.model.TripType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BookingResponse(
        String pnr,
        BookingStatus status,
        TripType tripType,
        String currency,
        Instant createdAt,
        Instant holdExpiresAt,
        Instant confirmedAt,
        Instant cancelledAt,
        ContactDetails contact,
        List<SegmentResponse> segments,
        List<PassengerResponse> passengers,
        BigDecimal baseFareTotal,
        BigDecimal taxTotal,
        BigDecimal seatChargeTotal,
        BigDecimal totalAmount,
        BigDecimal refundAmount,
        long milesEarned,
        PaymentSummary payment,
        BookingActions actions
) {
}
