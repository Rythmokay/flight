package org.flight.backend.dto.response;

import org.flight.backend.model.enums.CouponStatus;
import org.flight.backend.model.enums.SeatType;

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
