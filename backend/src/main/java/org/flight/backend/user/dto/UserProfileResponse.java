package org.flight.backend.user.dto;

import org.flight.backend.common.model.Gender;
import org.flight.backend.common.model.Title;
import org.flight.backend.user.LoyaltyTier;
import org.flight.backend.user.Role;
import org.flight.backend.user.User;

import java.time.Instant;
import java.time.LocalDate;

public record UserProfileResponse(
        Long id,
        Title title,
        String firstName,
        String lastName,
        String email,
        String phoneCountryCode,
        String phoneNumber,
        LocalDate dateOfBirth,
        Gender gender,
        String nationality,
        Role role,
        String loyaltyNumber,
        LoyaltyTier loyaltyTier,
        long milesBalance,
        Instant memberSince
) {

    public static UserProfileResponse from(User user) {
        return new UserProfileResponse(
                user.getId(), user.getTitle(), user.getFirstName(), user.getLastName(), user.getEmail(),
                user.getPhoneCountryCode(), user.getPhoneNumber(), user.getDateOfBirth(), user.getGender(),
                user.getNationality(), user.getRole(), user.getLoyaltyNumber(), user.getLoyaltyTier(),
                user.getMilesBalance(), user.getCreatedAt());
    }
}
