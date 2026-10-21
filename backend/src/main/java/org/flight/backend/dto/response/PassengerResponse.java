package org.flight.backend.dto.response;

import org.flight.backend.model.enums.Gender;
import org.flight.backend.model.enums.MealPreference;
import org.flight.backend.model.enums.PassengerType;
import org.flight.backend.model.enums.SpecialAssistance;
import org.flight.backend.model.enums.Title;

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
