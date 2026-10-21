package org.flight.backend.booking;

import org.flight.backend.booking.model.Booking;
import org.flight.backend.booking.model.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByPnr(String pnr);

    boolean existsByPnr(String pnr);

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findByStatusAndHoldExpiresAtBefore(BookingStatus status, Instant cutoff);

    @Query("""
            select b from Booking b
            where (:status is null or b.status = :status)
              and (:term is null or b.pnr = upper(:term) or lower(b.contactEmail) like lower(concat('%', :term, '%')))
            order by b.createdAt desc
            """)
    Page<Booking> search(@Param("status") BookingStatus status, @Param("term") String term, Pageable pageable);

    long countByStatus(BookingStatus status);

    long countByCreatedAtAfter(Instant since);

    @Query("""
            select coalesce(sum(b.baseFareTotal + b.taxTotal + b.seatChargeTotal), 0) from Booking b
            where b.status = org.flight.backend.booking.model.BookingStatus.CONFIRMED
            """)
    BigDecimal confirmedRevenue();
}
