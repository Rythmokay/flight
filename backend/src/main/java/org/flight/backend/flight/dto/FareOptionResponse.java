package org.flight.backend.flight.dto;

import org.flight.backend.flight.model.CabinClass;
import org.flight.backend.flight.model.FareFamily;

import java.math.BigDecimal;
import java.util.List;

public record FareOptionResponse(
        Long fareId,
        FareFamily fareFamily,
        String displayName,
        CabinClass cabin,
        String bookingClass,
        BigDecimal adultFare,
        BigDecimal totalForAllPassengers,
        int seatsRemaining,
        boolean available,
        long milesEarned,
        List<PriceBreakdown> breakdown,
        FareRulesResponse rules
) {
}
