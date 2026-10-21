package org.flight.backend.dto.response;

import org.flight.backend.dto.request.ContactDetails;
import org.flight.backend.model.enums.BookingStatus;
import org.flight.backend.model.enums.TripType;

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
