package org.flight.backend.model;

import org.flight.backend.model.enums.PaymentMethod;
import org.flight.backend.model.enums.PaymentProvider;
import org.flight.backend.model.enums.PaymentStatus;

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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PaymentProvider provider = PaymentProvider.SANDBOX;

    /** Known once the customer has paid; null while a provider checkout is pending. */
    @Enumerated(EnumType.STRING)
    @Column(length = 12)
    private PaymentMethod method;

    /** Masked payment instrument, e.g. "Visa •••• 4242". Full card data is never stored. */
    @Column(nullable = false, length = 60)
    private String instrument;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Column(length = 40)
    private String transactionReference;

    /** Provider order id, e.g. Razorpay order_xxx. */
    @Column(length = 40, unique = true)
    private String providerOrderId;

    /** Provider payment id, e.g. Razorpay pay_xxx; needed for refunds. */
    @Column(length = 40)
    private String providerPaymentId;

    @Column(length = 200)
    private String failureReason;

    @Column(precision = 12, scale = 2)
    private BigDecimal refundedAmount;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
