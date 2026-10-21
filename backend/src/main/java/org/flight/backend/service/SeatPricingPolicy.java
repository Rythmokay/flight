package org.flight.backend.service;

import org.flight.backend.model.enums.FareFamily;
import org.flight.backend.model.enums.SeatType;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * What a passenger pays to choose a seat in advance. The price depends on the seat type
 * and on what the passenger's fare already includes.
 */
@Component
public class SeatPricingPolicy {

    public BigDecimal getPrice(SeatType seatType, FareFamily fareFamily) {
        if (seatType == SeatType.BUSINESS) {
            return BigDecimal.ZERO; // business seats are always included
        }
        if (seatType == SeatType.STANDARD && fareFamily.isStandardSeatIncluded()) {
            return BigDecimal.ZERO;
        }
        boolean isPremiumSeat = seatType == SeatType.PREFERRED || seatType == SeatType.EXTRA_LEGROOM;
        if (isPremiumSeat && fareFamily.isPreferredSeatIncluded()) {
            return BigDecimal.ZERO;
        }
        return seatType.getListPrice();
    }
}
