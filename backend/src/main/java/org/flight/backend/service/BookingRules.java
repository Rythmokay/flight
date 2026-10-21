package org.flight.backend.service;

import org.flight.backend.dto.response.BookingActions;
import org.flight.backend.model.Booking;
import org.flight.backend.model.BookingSegment;
import org.flight.backend.model.Passenger;
import org.flight.backend.model.TicketCoupon;
import org.flight.backend.model.enums.BookingStatus;
import org.flight.backend.model.enums.CouponStatus;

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

    /** What the customer may do with this booking right now (shown as buttons in the app). */
    public BookingActions actionsFor(Booking booking, Instant now) {
        return new BookingActions(canPay(booking, now), canSelectSeats(booking, now),
                canCancel(booking, now), canCheckIn(booking, now));
    }

    /** Only unpaid bookings whose seat hold has not run out can be paid for. */
    public boolean canPay(Booking booking, Instant now) {
        return booking.getStatus() == BookingStatus.HELD && !booking.isHoldExpired(now);
    }

    /** Seats can be chosen before payment, or afterwards until check-in closes on at least one flight. */
    public boolean canSelectSeats(Booking booking, Instant now) {
        if (canPay(booking, now)) {
            return true;
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            return false;
        }
        for (BookingSegment segment : booking.getSegments()) {
            if (isSeatChangeOpen(booking, segment, now)) {
                return true;
            }
        }
        return false;
    }

    /** Seats on one flight can change until check-in closes, and only while nobody has checked in. */
    public boolean isSeatChangeOpen(Booking booking, BookingSegment segment, Instant now) {
        boolean checkInStillOpen = now.isBefore(checkInPolicy.closesAt(segment.getFlight()));
        if (!checkInStillOpen) {
            return false;
        }
        for (Passenger passenger : booking.getPassengers()) {
            TicketCoupon coupon = passenger.couponFor(segment).orElse(null);
            if (coupon != null && isCheckedIn(coupon)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Unpaid bookings can always be cancelled (that just releases the seats).
     * Paid bookings can be cancelled until 3 hours before the first flight, if nobody has checked in.
     */
    public boolean canCancel(Booking booking, Instant now) {
        if (booking.getStatus() == BookingStatus.HELD) {
            return !booking.isHoldExpired(now);
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            return false;
        }
        for (TicketCoupon coupon : booking.allCoupons()) {
            if (isCheckedIn(coupon)) {
                return false;
            }
        }
        Instant firstDeparture = booking.getSegments().getFirst().getFlight().getScheduledDeparture();
        Instant cancellationDeadline = firstDeparture.minus(CANCELLATION_CUTOFF);
        return now.isBefore(cancellationDeadline);
    }

    /** A paid booking can check in when check-in is open for at least one of its flights. */
    public boolean canCheckIn(Booking booking, Instant now) {
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            return false;
        }
        for (BookingSegment segment : booking.getSegments()) {
            if (checkInPolicy.isOpen(segment.getFlight(), now)) {
                return true;
            }
        }
        return false;
    }

    private boolean isCheckedIn(TicketCoupon coupon) {
        return coupon.getStatus() == CouponStatus.CHECKED_IN || coupon.getStatus() == CouponStatus.BOARDED;
    }
}
