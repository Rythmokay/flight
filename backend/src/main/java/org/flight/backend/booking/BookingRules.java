package org.flight.backend.booking;

import org.flight.backend.booking.model.Booking;
import org.flight.backend.booking.model.BookingSegment;
import org.flight.backend.booking.model.BookingStatus;
import org.flight.backend.booking.model.CouponStatus;
import org.flight.backend.checkin.CheckInPolicy;
import org.flight.backend.booking.dto.BookingActions;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Central place for the conditions under which a booking may be paid, changed, cancelled or checked in.
 */
@Component
public class BookingRules {

    /** Online cancellations close this long before the first departure. */
    public static final Duration CANCELLATION_CUTOFF = Duration.ofHours(3);

    private final CheckInPolicy checkInPolicy;

    public BookingRules(CheckInPolicy checkInPolicy) {
        this.checkInPolicy = checkInPolicy;
    }

    public BookingActions actionsFor(Booking booking, Instant now) {
        return new BookingActions(canPay(booking, now), canSelectSeats(booking, now),
                canCancel(booking, now), canCheckIn(booking, now));
    }

    public boolean canPay(Booking booking, Instant now) {
        return booking.getStatus() == BookingStatus.HELD && !booking.isHoldExpired(now);
    }

    public boolean canSelectSeats(Booking booking, Instant now) {
        if (canPay(booking, now)) {
            return true;
        }
        return booking.getStatus() == BookingStatus.CONFIRMED
                && booking.getSegments().stream().anyMatch(s -> isSeatChangeOpen(booking, s, now));
    }

    public boolean isSeatChangeOpen(Booking booking, BookingSegment segment, Instant now) {
        boolean beforeClose = now.isBefore(checkInPolicy.closesAt(segment.getFlight()));
        boolean notCheckedIn = booking.getPassengers().stream()
                .flatMap(p -> p.couponFor(segment).stream())
                .noneMatch(c -> c.getStatus() == CouponStatus.CHECKED_IN || c.getStatus() == CouponStatus.BOARDED);
        return beforeClose && notCheckedIn;
    }

    public boolean canCancel(Booking booking, Instant now) {
        if (booking.getStatus() == BookingStatus.HELD) {
            return !booking.isHoldExpired(now);
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            return false;
        }
        boolean anyCheckedIn = booking.allCoupons().stream()
                .anyMatch(c -> c.getStatus() == CouponStatus.CHECKED_IN || c.getStatus() == CouponStatus.BOARDED);
        Instant firstDeparture = booking.getSegments().getFirst().getFlight().getScheduledDeparture();
        return !anyCheckedIn && now.isBefore(firstDeparture.minus(CANCELLATION_CUTOFF));
    }

    public boolean canCheckIn(Booking booking, Instant now) {
        return booking.getStatus() == BookingStatus.CONFIRMED
                && booking.getSegments().stream().anyMatch(s -> checkInPolicy.isOpen(s.getFlight(), now));
    }
}
