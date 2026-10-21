package org.flight.backend.service;

import org.flight.backend.model.Booking;
import org.flight.backend.model.TicketCoupon;
import org.flight.backend.model.enums.BookingStatus;
import org.flight.backend.model.enums.CouponStatus;
import org.flight.backend.repository.BookingRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Releases the inventory of unpaid bookings once their hold time lapses.
 */
@Component
public class HoldExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(HoldExpiryJob.class);

    private final BookingRepository bookingRepository;
    private final InventoryService inventoryService;

    public HoldExpiryJob(BookingRepository bookingRepository, InventoryService inventoryService) {
        this.bookingRepository = bookingRepository;
        this.inventoryService = inventoryService;
    }

    @Scheduled(fixedDelayString = "PT1M", initialDelayString = "PT30S")
    @Transactional
    public void expireLapsedHolds() {
        List<Booking> lapsed = bookingRepository.findByStatusAndHoldExpiresAtBefore(BookingStatus.HELD, Instant.now());
        for (Booking booking : lapsed) {
            inventoryService.release(booking);
            for (TicketCoupon coupon : booking.allCoupons()) {
                coupon.setStatus(CouponStatus.VOID);
            }
            booking.setStatus(BookingStatus.EXPIRED);
        }
        if (!lapsed.isEmpty()) {
            log.info("Released {} expired booking hold(s)", lapsed.size());
        }
    }
}
