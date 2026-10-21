package org.flight.backend.booking.dto;

import org.flight.backend.booking.model.MealPreference;
import org.flight.backend.booking.model.SpecialAssistance;
import org.flight.backend.common.model.Gender;
import org.flight.backend.common.model.PassengerType;
import org.flight.backend.common.model.Title;

import java.time.LocalDate;
import java.util.List;

public record PassengerResponse(
        Long id,
        PassengerType type,
        Title title,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        Gender gender,
        String nationality,
        String passportNumberMasked,
        LocalDate passportExpiry,
        String frequentFlyerNumber,
        MealPreference mealPreference,
        SpecialAssistance specialAssistance,
        Long accompanyingAdultId,
        String ticketNumber,
        List<CouponResponse> coupons
) {
}
