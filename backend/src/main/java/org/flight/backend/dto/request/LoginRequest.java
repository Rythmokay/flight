package org.flight.backend.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Members can sign in with either their email address or their Rythm Miles membership number.
 */
public record LoginRequest(
        @NotBlank(message = "Enter your email or membership number") String identifier,
        @NotBlank(message = "Password is required") String password
) {
}
