package org.flight.backend.dto.request;

import org.flight.backend.model.enums.Gender;
import org.flight.backend.model.enums.Title;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record RegisterRequest(
        @NotNull(message = "Title is required") Title title,

        @NotBlank(message = "First name is required")
        @Pattern(regexp = "^[A-Za-z][A-Za-z '\\-]{0,59}$", message = "Use letters only, exactly as shown on your passport")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Pattern(regexp = "^[A-Za-z][A-Za-z '\\-]{0,59}$", message = "Use letters only, exactly as shown on your passport")
        String lastName,

        @NotBlank(message = "Email address is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 120)
        String email,

        @NotBlank(message = "Country code is required")
        @Pattern(regexp = "^\\+\\d{1,4}$", message = "Enter a valid country code, e.g. +91")
        String phoneCountryCode,

        @NotBlank(message = "Mobile number is required")
        @Pattern(regexp = "^\\d{6,15}$", message = "Enter a valid mobile number")
        String phoneNumber,

        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        Gender gender,

        @Pattern(regexp = "^[A-Z]{2}$", message = "Select a nationality")
        String nationality,

        @NotBlank(message = "Password is required")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,64}$",
                message = "Use 8+ characters with upper and lower case letters and a number")
        String password,

        @AssertTrue(message = "Please accept the Conditions of Carriage and Privacy Policy")
        boolean acceptTerms
) {
}
