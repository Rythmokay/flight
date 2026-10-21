package org.flight.backend.service;

import org.flight.backend.dto.response.CancellationQuote;
import org.flight.backend.exception.BusinessRuleException;
import org.flight.backend.model.Booking;
import org.flight.backend.model.BookingSegment;
import org.flight.backend.model.TicketCoupon;
import org.flight.backend.model.enums.BookingStatus;
import org.flight.backend.model.enums.CouponStatus;
import org.flight.backend.model.enums.FareFamily;
import org.flight.backend.model.enums.PassengerType;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Calculates and applies refunds when a customer cancels.
 * <ul>
 *   <li>Refundable fares: base fare minus the fare family's cancellation fee, plus all taxes.</li>
 *   <li>Non-refundable fares: only government taxes and airport charges are refunded.</li>
 *   <li>Seat selection charges are non-refundable.</li>
 * </ul>
 */
@Service
public class CancellationService {

    private final BookingRules bookingRules;
    private final InventoryService inventoryService;
    private final PaymentService paymentService;

    public CancellationService(BookingRules bookingRules, InventoryService inventoryService, PaymentService paymentService) {
        this.bookingRules = bookingRules;
        this.inventoryService = inventoryService;
        this.paymentService = paymentService;
    }

    public CancellationQuote quote(Booking booking) {
        if (booking.getStatus() == BookingStatus.HELD) {
            return new CancellationQuote(booking.getPnr(), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                    BigDecimal.ZERO, booking.getCurrency(),
                    List.of("This booking has not been paid for. Cancelling releases the held seats."));
        }

        BigDecimal fees = BigDecimal.ZERO;
        BigDecimal nonRefundable = booking.getSeatChargeTotal();
        BigDecimal refund = BigDecimal.ZERO;
        List<String> notes = new ArrayList<>();

        for (TicketCoupon coupon : booking.allCoupons()) {
            FareFamily family = coupon.getSegment().getFareFamily();
            if (!family.isRefundable()) {
                nonRefundable = nonRefundable.add(coupon.getBaseFare());
                refund = refund.add(coupon.getTaxes());
                continue;
            }
            BigDecimal fee = coupon.getPassenger().getType() == PassengerType.INF
                    ? BigDecimal.ZERO
                    : BigDecimal.valueOf(family.getCancellationFee()).min(coupon.getBaseFare());
            fees = fees.add(fee);
            refund = refund.add(coupon.getBaseFare().subtract(fee)).add(coupon.getTaxes());
        }

        boolean hasNonRefundableFare = false;
        for (BookingSegment segment : booking.getSegments()) {
            if (!segment.getFareFamily().isRefundable()) {
                hasNonRefundableFare = true;
            }
        }
        if (hasNonRefundableFare) {
            notes.add("Saver fares are non-refundable; government taxes and airport charges are refunded.");
        }
        if (booking.getSeatChargeTotal().signum() > 0) {
            notes.add("Seat selection charges are non-refundable.");
        }
        notes.add("Refunds are returned to the original form of payment within 7 working days.");

        return new CancellationQuote(booking.getPnr(), booking.getTotalAmount(), fees, nonRefundable, refund,
                booking.getCurrency(), notes);
    }

    public CancellationQuote cancel(Booking booking) {
        if (!bookingRules.canCancel(booking, Instant.now())) {
            throw new BusinessRuleException("CANCELLATION_NOT_ALLOWED", booking.getStatus() == BookingStatus.CONFIRMED
                    ? "This booking can no longer be cancelled online. Cancellation closes 3 hours before departure or once you have checked in."
                    : "This booking cannot be cancelled");
        }

        CancellationQuote quote = quote(booking);
        boolean ticketed = booking.getStatus() == BookingStatus.CONFIRMED;
        if (ticketed) {
            paymentService.refund(booking, quote.refundAmount());
            if (booking.getUser() != null) {
                booking.getUser().debitMiles(booking.getMilesEarned());
            }
        }

        CouponStatus finalStatus = ticketed ? CouponStatus.REFUNDED : CouponStatus.VOID;
        for (TicketCoupon coupon : booking.allCoupons()) {
            coupon.setStatus(finalStatus);
        }
        inventoryService.release(booking);

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(Instant.now());
        booking.setRefundAmount(quote.refundAmount());
        booking.setHoldExpiresAt(null);
        return quote;
    }
}
