package org.flight.backend.dto.response;

import org.flight.backend.model.User;
import org.flight.backend.model.enums.Gender;
import org.flight.backend.model.enums.LoyaltyTier;
import org.flight.backend.model.enums.Role;
import org.flight.backend.model.enums.Title;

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
