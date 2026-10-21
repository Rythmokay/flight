package org.flight.backend.booking.dto;

import org.flight.backend.booking.model.BookingStatus;
import org.flight.backend.booking.model.TripType;
import org.flight.backend.flight.dto.FlightSummary;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BookingListItem(
        String pnr,
        BookingStatus status,
        TripType tripType,
        Instant createdAt,
        int passengerCount,
        String leadPassenger,
        BigDecimal totalAmount,
        String currency,
        List<FlightSummary> flights
) {
}
