package org.flight.backend.repository;

import org.flight.backend.model.TicketCoupon;
import org.flight.backend.model.enums.FareFamily;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface TicketCouponRepository extends JpaRepository<TicketCoupon, Long> {

    /** Seats taken by live reservations on a flight. */
    @Query("""
            select c from TicketCoupon c
            where c.segment.flight.id = :flightId and c.seatNumber is not null
              and c.status not in (org.flight.backend.model.enums.CouponStatus.REFUNDED,
                                   org.flight.backend.model.enums.CouponStatus.VOID)
              and c.segment.booking.status in (org.flight.backend.model.enums.BookingStatus.HELD,
                                               org.flight.backend.model.enums.BookingStatus.CONFIRMED)
            """)
    List<TicketCoupon> findActiveSeatAssignments(@Param("flightId") Long flightId);

    /** Seated passengers booked through this system in the given fare families on a flight. */
    @Query("""
            select count(c) from TicketCoupon c
            where c.segment.flight.id = :flightId and c.segment.fareFamily in :families
              and c.passenger.type <> org.flight.backend.model.enums.PassengerType.INF
              and c.status not in (org.flight.backend.model.enums.CouponStatus.REFUNDED,
                                   org.flight.backend.model.enums.CouponStatus.VOID)
              and c.segment.booking.status in (org.flight.backend.model.enums.BookingStatus.HELD,
                                               org.flight.backend.model.enums.BookingStatus.CONFIRMED)
            """)
    long countSeatedPassengers(@Param("flightId") Long flightId, @Param("families") Collection<FareFamily> families);

    @Query("select coalesce(max(c.boardingSequence), 0) from TicketCoupon c where c.segment.flight.id = :flightId")
    int maxBoardingSequence(@Param("flightId") Long flightId);
}
