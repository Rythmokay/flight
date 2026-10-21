package org.flight.backend.repository;

import org.flight.backend.model.Booking;
import org.flight.backend.model.enums.BookingStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long>, JpaSpecificationExecutor<Booking> {

    Optional<Booking> findByPnr(String pnr);

    boolean existsByPnr(String pnr);

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findByStatusAndHoldExpiresAtBefore(BookingStatus status, Instant cutoff);

    long countByStatus(BookingStatus status);

    long countByCreatedAtAfter(Instant since);

    @Query("""
            select coalesce(sum(b.baseFareTotal + b.taxTotal + b.seatChargeTotal), 0) from Booking b
            where b.status = org.flight.backend.model.enums.BookingStatus.CONFIRMED
            """)
    BigDecimal confirmedRevenue();
}
