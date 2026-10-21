package org.flight.backend.dto.response;

import org.flight.backend.model.enums.BookingStatus;
import org.flight.backend.model.enums.TripType;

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
