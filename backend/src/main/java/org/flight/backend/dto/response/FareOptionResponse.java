package org.flight.backend.dto.response;

import org.flight.backend.model.enums.CabinClass;
import org.flight.backend.model.enums.FareFamily;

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
