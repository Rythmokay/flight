package org.flight.backend.repository;

import org.flight.backend.model.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByLoyaltyNumberIgnoreCase(String loyaltyNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByLoyaltyNumber(String loyaltyNumber);
}
