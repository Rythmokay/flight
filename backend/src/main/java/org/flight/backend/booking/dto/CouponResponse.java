package org.flight.backend.booking.dto;

import org.flight.backend.booking.model.CouponStatus;
import org.flight.backend.seat.SeatType;

import java.math.BigDecimal;

public record CouponResponse(
        Long segmentId,
        int couponNumber,
        BigDecimal baseFare,
        BigDecimal taxes,
        String seatNumber,
        SeatType seatType,
        BigDecimal seatCharge,
        CouponStatus status,
        Integer boardingSequence
) {
}
