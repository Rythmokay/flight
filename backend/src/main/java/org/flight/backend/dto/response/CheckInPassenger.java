package org.flight.backend.dto.response;

import org.flight.backend.model.enums.CouponStatus;
import org.flight.backend.model.enums.PassengerType;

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
