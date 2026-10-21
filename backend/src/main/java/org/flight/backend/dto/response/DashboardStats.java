package org.flight.backend.dto.response;

import java.math.BigDecimal;

public record DashboardStats(
        long totalBookings,
        long confirmedBookings,
        long heldBookings,
        long cancelledBookings,
        long bookingsLast24Hours,
        BigDecimal confirmedRevenue,
        String currency,
        long flightsToday,
        long registeredMembers
) {
}
