package org.flight.backend.model;

import org.flight.backend.model.enums.CouponStatus;
import org.flight.backend.model.enums.SeatType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A flight coupon: one passenger on one segment. Holds the priced fare, seat and check-in state.
 */
@Entity
@Table(name = "ticket_coupons",
        uniqueConstraints = @UniqueConstraint(name = "ux_coupon_passenger_segment", columnNames = {"passenger_id", "segment_id"}))
@Getter
@Setter
@NoArgsConstructor
public class TicketCoupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "passenger_id")
    private Passenger passenger;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "segment_id")
    private BookingSegment segment;

    @Column(nullable = false)
    private int couponNumber;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal baseFare;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal taxes;

    @Column(length = 4)
    private String seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private SeatType seatType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal seatCharge = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private CouponStatus status = CouponStatus.PENDING;

    private Instant checkedInAt;

    /** Boarding pass sequence number, unique per flight. */
    private Integer boardingSequence;

    private Integer boardingGroup;
}
