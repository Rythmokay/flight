package org.flight.backend.repository;

import org.flight.backend.model.Payment;
import org.flight.backend.model.enums.PaymentStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByProviderOrderId(String providerOrderId);

    Optional<Payment> findFirstByBookingIdAndStatusInOrderByCreatedAtDesc(Long bookingId,
                                                                          java.util.Collection<PaymentStatus> statuses);
}
