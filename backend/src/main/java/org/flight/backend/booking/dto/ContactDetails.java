package org.flight.backend.booking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ContactDetails(
        @NotBlank(message = "Email address is required") @Email(message = "Enter a valid email address") String email,
        @NotBlank(message = "Country code is required")
        @Pattern(regexp = "^\\+\\d{1,4}$", message = "Enter a valid country code") String phoneCountryCode,
        @NotBlank(message = "Mobile number is required")
        @Pattern(regexp = "^\\d{6,15}$", message = "Enter a valid mobile number") String phoneNumber
) {
}
