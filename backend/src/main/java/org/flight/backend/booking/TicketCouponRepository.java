package org.flight.backend.booking;

import org.flight.backend.booking.model.TicketCoupon;
import org.flight.backend.flight.model.FareFamily;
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
              and c.status not in (org.flight.backend.booking.model.CouponStatus.REFUNDED,
                                   org.flight.backend.booking.model.CouponStatus.VOID)
              and c.segment.booking.status in (org.flight.backend.booking.model.BookingStatus.HELD,
                                               org.flight.backend.booking.model.BookingStatus.CONFIRMED)
            """)
    List<TicketCoupon> findActiveSeatAssignments(@Param("flightId") Long flightId);

    /** Seated passengers booked through this system in the given fare families on a flight. */
    @Query("""
            select count(c) from TicketCoupon c
            where c.segment.flight.id = :flightId and c.segment.fareFamily in :families
              and c.passenger.type <> org.flight.backend.common.model.PassengerType.INF
              and c.status not in (org.flight.backend.booking.model.CouponStatus.REFUNDED,
                                   org.flight.backend.booking.model.CouponStatus.VOID)
              and c.segment.booking.status in (org.flight.backend.booking.model.BookingStatus.HELD,
                                               org.flight.backend.booking.model.BookingStatus.CONFIRMED)
            """)
    long countSeatedPassengers(@Param("flightId") Long flightId, @Param("families") Collection<FareFamily> families);

    @Query("select coalesce(max(c.boardingSequence), 0) from TicketCoupon c where c.segment.flight.id = :flightId")
    int maxBoardingSequence(@Param("flightId") Long flightId);
}
