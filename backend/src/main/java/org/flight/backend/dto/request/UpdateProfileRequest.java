package org.flight.backend.dto.request;

import org.flight.backend.model.enums.Gender;
import org.flight.backend.model.enums.Title;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record UpdateProfileRequest(
        @NotNull(message = "Title is required") Title title,
        @NotBlank(message = "First name is required")
        @Pattern(regexp = "^[A-Za-z][A-Za-z '\\-]{0,59}$", message = "Use letters only, as shown on your passport")
        String firstName,
        @NotBlank(message = "Last name is required")
        @Pattern(regexp = "^[A-Za-z][A-Za-z '\\-]{0,59}$", message = "Use letters only, as shown on your passport")
        String lastName,
        @NotBlank(message = "Country code is required")
        @Pattern(regexp = "^\\+\\d{1,4}$", message = "Enter a valid country code, e.g. +91")
        String phoneCountryCode,
        @NotBlank(message = "Mobile number is required")
        @Pattern(regexp = "^\\d{6,15}$", message = "Enter a valid mobile number")
        String phoneNumber,
        @Past(message = "Date of birth must be in the past") LocalDate dateOfBirth,
        Gender gender,
        @Pattern(regexp = "^[A-Z]{2}$", message = "Select a nationality") String nationality
) {
}
