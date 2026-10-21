package org.flight.backend.booking.dto;

import jakarta.validation.constraints.*;
import org.flight.backend.booking.model.MealPreference;
import org.flight.backend.booking.model.SpecialAssistance;
import org.flight.backend.common.model.Gender;
import org.flight.backend.common.model.PassengerType;
import org.flight.backend.common.model.Title;

import java.time.LocalDate;

public record PassengerRequest(
        @NotNull PassengerType type,
        @NotNull(message = "Title is required") Title title,

        @NotBlank(message = "First name is required")
        @Pattern(regexp = "^[A-Za-z][A-Za-z '\\-]{0,59}$", message = "Use letters only, as shown on the passport")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Pattern(regexp = "^[A-Za-z][A-Za-z '\\-]{0,59}$", message = "Use letters only, as shown on the passport")
        String lastName,

        @NotNull(message = "Date of birth is required") @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        @NotNull(message = "Gender is required") Gender gender,

        @Pattern(regexp = "^[A-Z]{2}$", message = "Select a nationality") String nationality,

        @Pattern(regexp = "^[A-Za-z0-9]{6,12}$", message = "Enter a valid passport number") String passportNumber,
        LocalDate passportExpiry,
        @Pattern(regexp = "^[A-Z]{2}$", message = "Select the issuing country") String passportIssuingCountry,

        @Pattern(regexp = "^[A-Za-z0-9]{6,15}$", message = "Enter a valid frequent flyer number") String frequentFlyerNumber,
        MealPreference mealPreference,
        SpecialAssistance specialAssistance,

        /** Index (in the passenger list) of the adult an infant travels with. */
        Integer accompanyingAdultIndex
) {
}
