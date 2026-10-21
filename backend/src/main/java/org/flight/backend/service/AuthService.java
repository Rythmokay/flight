package org.flight.backend.service;

import org.flight.backend.dto.request.LoginRequest;
import org.flight.backend.dto.request.RegisterRequest;
import org.flight.backend.dto.response.AuthResponse;
import org.flight.backend.dto.response.UserProfileResponse;
import org.flight.backend.exception.BusinessRuleException;
import org.flight.backend.model.User;
import org.flight.backend.repository.UserRepository;
import org.flight.backend.util.ReferenceGenerator;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;
import java.util.Optional;

@Service
public class AuthService {

    private static final int MINIMUM_MEMBER_AGE = 16;
    private static final long WELCOME_BONUS_MILES = 1_000;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleException("EMAIL_IN_USE",
                    "An account with this email already exists. Please sign in instead.", HttpStatus.CONFLICT);
        }
        if (Period.between(request.dateOfBirth(), LocalDate.now()).getYears() < MINIMUM_MEMBER_AGE) {
            throw new BusinessRuleException("UNDERAGE_MEMBER",
                    "You must be at least " + MINIMUM_MEMBER_AGE + " years old to create an account");
        }

        User user = new User();
        user.setTitle(request.title());
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPhoneCountryCode(request.phoneCountryCode());
        user.setPhoneNumber(request.phoneNumber());
        user.setDateOfBirth(request.dateOfBirth());
        user.setGender(request.gender());
        user.setNationality(request.nationality());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setLoyaltyNumber(nextLoyaltyNumber());
        user.creditMiles(WELCOME_BONUS_MILES);
        userRepository.save(user);

        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String identifier = request.identifier().trim();
        Optional<User> user = identifier.contains("@")
                ? userRepository.findByEmailIgnoreCase(identifier)
                : userRepository.findByLoyaltyNumberIgnoreCase(identifier.replace(" ", ""));

        return user
                .filter(foundUser -> passwordEncoder.matches(request.password(), foundUser.getPasswordHash()))
                .map(this::toResponse)
                .orElseThrow(() -> new BadCredentialsException("The email/membership number or password is incorrect"));
    }

    private AuthResponse toResponse(User user) {
        TokenService.IssuedToken token = tokenService.issue(user);
        return new AuthResponse(token.value(), "Bearer", token.expiresAt(), UserProfileResponse.from(user));
    }

    private String nextLoyaltyNumber() {
        String candidate;
        do {
            candidate = "AX" + ReferenceGenerator.digits(9);
        } while (userRepository.existsByLoyaltyNumber(candidate));
        return candidate;
    }
}
