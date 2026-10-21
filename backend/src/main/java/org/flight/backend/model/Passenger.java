package org.flight.backend.model;

import org.flight.backend.model.enums.Gender;
import org.flight.backend.model.enums.MealPreference;
import org.flight.backend.model.enums.PassengerType;
import org.flight.backend.model.enums.SpecialAssistance;
import org.flight.backend.model.enums.Title;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "passengers")
@Getter
@Setter
@NoArgsConstructor
public class Passenger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Column(nullable = false)
    private int sequence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private PassengerType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 8)
    private Title title;

    @Column(nullable = false, length = 60)
    private String firstName;

    @Column(nullable = false, length = 60)
    private String lastName;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private Gender gender;

    @Column(length = 2)
    private String nationality;

    @Column(length = 20)
    private String passportNumber;

    private LocalDate passportExpiry;

    @Column(length = 2)
    private String passportIssuingCountry;

    @Column(length = 20)
    private String frequentFlyerNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MealPreference mealPreference = MealPreference.STANDARD;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 6)
    private SpecialAssistance specialAssistance = SpecialAssistance.NONE;

    /** For infants: the adult on whose lap the infant travels. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accompanying_adult_id")
    private Passenger accompanyingAdult;

    /** 13-digit electronic ticket number, assigned on ticketing. */
    @Column(length = 14)
    private String ticketNumber;

    @OneToMany(mappedBy = "passenger", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("couponNumber asc")
    private List<TicketCoupon> coupons = new ArrayList<>();

    public void addCoupon(TicketCoupon coupon) {
        coupon.setPassenger(this);
        coupons.add(coupon);
    }

    public Optional<TicketCoupon> couponFor(BookingSegment segment) {
        for (TicketCoupon coupon : coupons) {
            if (coupon.getSegment().getId().equals(segment.getId())) {
                return Optional.of(coupon);
            }
        }
        return Optional.empty();
    }

    /** Name in the airline reservation format, e.g. SHARMA/ANANYA MS. */
    public String getReservationName() {
        return (lastName + "/" + firstName + " " + title).toUpperCase();
    }
}
