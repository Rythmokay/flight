package org.flight.backend.checkin.dto;

import org.flight.backend.booking.model.CouponStatus;
import org.flight.backend.common.model.PassengerType;

public record CheckInPassenger(
        Long passengerId,
        String name,
        PassengerType type,
        String seatNumber,
        CouponStatus status,
        boolean checkedIn,
        String infantName
) {
}
