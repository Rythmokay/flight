package org.flight.backend.model;

import org.flight.backend.model.enums.Gender;
import org.flight.backend.model.enums.LoyaltyTier;
import org.flight.backend.model.enums.Role;
import org.flight.backend.model.enums.Title;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "users", indexes = @Index(name = "ux_users_email", columnList = "email", unique = true))
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 8)
    private Title title;

    @Column(nullable = false, length = 60)
    private String firstName;

    @Column(nullable = false, length = 60)
    private String lastName;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(nullable = false, length = 6)
    private String phoneCountryCode;

    @Column(nullable = false, length = 15)
    private String phoneNumber;

    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(length = 12)
    private Gender gender;

    /** ISO 3166-1 alpha-2 country code. */
    @Column(length = 2)
    private String nationality;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private Role role = Role.CUSTOMER;

    @Column(nullable = false, unique = true, length = 12)
    private String loyaltyNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private LoyaltyTier loyaltyTier = LoyaltyTier.BLUE;

    @Column(nullable = false)
    private long milesBalance;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public void creditMiles(long miles) {
        milesBalance += miles;
        loyaltyTier = LoyaltyTier.forMiles(milesBalance);
    }

    public void debitMiles(long miles) {
        milesBalance = Math.max(0, milesBalance - miles);
    }
}
