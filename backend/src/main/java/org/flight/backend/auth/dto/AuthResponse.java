package org.flight.backend.auth.dto;

import org.flight.backend.user.dto.UserProfileResponse;

import java.time.Instant;

public record AuthResponse(String accessToken, String tokenType, Instant expiresAt, UserProfileResponse user) {
}
