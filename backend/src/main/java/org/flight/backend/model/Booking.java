package org.flight.backend.model;

import org.flight.backend.model.enums.BookingStatus;
import org.flight.backend.model.enums.TripType;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Passenger name record (PNR): the reservation holding segments, passengers and payment.
 */
@Entity
@Table(name = "bookings", indexes = {
        @Index(name = "ux_booking_pnr", columnList = "pnr", unique = true),
        @Index(name = "ix_booking_status_hold", columnList = "status, holdExpiresAt")
})
@Getter
@Setter
@NoArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Six character record locator. */
    @Column(nullable = false, length = 6)
    private String pnr;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private BookingStatus status = BookingStatus.HELD;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private TripType tripType;

    @Column(nullable = false, length = 120)
    private String contactEmail;

    @Column(nullable = false, length = 6)
    private String contactPhoneCountryCode;

    @Column(nullable = false, length = 15)
    private String contactPhone;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal baseFareTotal = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal taxTotal = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal seatChargeTotal = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal refundAmount;

    @Column(nullable = false)
    private long milesEarned;

    private Instant holdExpiresAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant confirmedAt;

    private Instant cancelledAt;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequence asc")
    private List<BookingSegment> segments = new ArrayList<>();

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequence asc")
    private List<Passenger> passengers = new ArrayList<>();

    @Version
    private long version;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public void addSegment(BookingSegment segment) {
        segment.setBooking(this);
        segments.add(segment);
    }

    public void addPassenger(Passenger passenger) {
        passenger.setBooking(this);
        passengers.add(passenger);
    }

    public BigDecimal getTotalAmount() {
        return baseFareTotal.add(taxTotal).add(seatChargeTotal);
    }

    public boolean isHoldExpired(Instant now) {
        return status == BookingStatus.HELD && holdExpiresAt != null && now.isAfter(holdExpiresAt);
    }

    public List<TicketCoupon> allCoupons() {
        List<TicketCoupon> coupons = new ArrayList<>();
        for (Passenger passenger : passengers) {
            coupons.addAll(passenger.getCoupons());
        }
        return coupons;
    }

    /** Adds up the seat charges of every passenger on every flight. */
    public void recalculateSeatCharges() {
        BigDecimal total = BigDecimal.ZERO;
        for (TicketCoupon coupon : allCoupons()) {
            total = total.add(coupon.getSeatCharge());
        }
        seatChargeTotal = total;
    }
}
