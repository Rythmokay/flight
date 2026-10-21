package org.flight.backend.service;

import org.flight.backend.config.AppProperties;
import org.flight.backend.model.Booking;
import org.flight.backend.model.Passenger;
import org.flight.backend.model.enums.BookingStatus;
import org.flight.backend.model.enums.CouponStatus;
import org.flight.backend.util.ReferenceGenerator;

import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Issues electronic tickets once a booking is paid for: each passenger receives a 13-digit
 * ticket number (3-digit airline accounting code + 10-digit serial) and their coupons become open for use.
 */
@Service
public class TicketingService {

    private final String accountingCode;

    public TicketingService(AppProperties properties) {
        this.accountingCode = properties.airline().ticketPrefix();
    }

    public void issueTickets(Booking booking) {
        for (Passenger passenger : booking.getPassengers()) {
            passenger.setTicketNumber(accountingCode + ReferenceGenerator.digits(10));
            passenger.getCoupons().forEach(coupon -> coupon.setStatus(CouponStatus.OPEN));
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setConfirmedAt(Instant.now());
        booking.setHoldExpiresAt(null);
        if (booking.getUser() != null && booking.getMilesEarned() > 0) {
            booking.getUser().creditMiles(booking.getMilesEarned());
        }
    }
}
