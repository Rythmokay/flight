package org.flight.backend.seed;

import org.flight.backend.booking.BookingRepository;
import org.flight.backend.booking.CancellationService;
import org.flight.backend.booking.TicketCouponRepository;
import org.flight.backend.booking.dto.CancellationQuote;
import org.flight.backend.booking.model.*;
import org.flight.backend.common.exception.BusinessRuleException;
import org.flight.backend.common.model.PassengerType;
import org.flight.backend.common.util.ReferenceGenerator;
import org.flight.backend.config.AppProperties;
import org.flight.backend.flight.FarePricingService;
import org.flight.backend.flight.FlightRepository;
import org.flight.backend.flight.dto.PriceBreakdown;
import org.flight.backend.flight.model.Flight;
import org.flight.backend.flight.model.FlightFare;
import org.flight.backend.payment.Payment;
import org.flight.backend.payment.PaymentMethod;
import org.flight.backend.payment.PaymentRepository;
import org.flight.backend.payment.PaymentStatus;
import org.flight.backend.seat.SeatSelectionService;
import org.flight.backend.user.User;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Creates fully formed reservations for demo data, at any point in their lifecycle
 * (including flights that have already operated, which the customer-facing services rightly refuse).
 * Pricing, seat assignment and refund calculation reuse the production services so the data is consistent.
 */
@Component
class DemoBookingFactory {

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final TicketCouponRepository couponRepository;
    private final PaymentRepository paymentRepository;
    private final FarePricingService pricingService;
    private final SeatSelectionService seatSelectionService;
    private final CancellationService cancellationService;
    private final AppProperties properties;

    DemoBookingFactory(BookingRepository bookingRepository, FlightRepository flightRepository,
                       TicketCouponRepository couponRepository, PaymentRepository paymentRepository,
                       FarePricingService pricingService, SeatSelectionService seatSelectionService,
                       CancellationService cancellationService, AppProperties properties) {
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.couponRepository = couponRepository;
        this.paymentRepository = paymentRepository;
        this.pricingService = pricingService;
        this.seatSelectionService = seatSelectionService;
        this.cancellationService = cancellationService;
        this.properties = properties;
    }

    Optional<Booking> create(User user, DemoBookingStage stage, PaymentMethod method,
                             List<DemoLeg> legs, List<DemoTraveller> travellers) {
        List<FlightFare> fares = new ArrayList<>();
        for (DemoLeg leg : legs) {
            Optional<FlightFare> fare = findFare(leg);
            if (fare.isEmpty()) {
                return Optional.empty();
            }
            fares.add(fare.get());
        }

        Booking booking = newBooking(user, legs.size() == 2 ? TripType.ROUND_TRIP : TripType.ONE_WAY, fares);
        addPassengers(booking, travellers);
        price(booking, user);

        boolean holdsInventory = stage != DemoBookingStage.EXPIRED && stage != DemoBookingStage.CANCELLED;
        if (holdsInventory) {
            int seated = (int) travellers.stream().filter(t -> t.type().occupiesSeat()).count();
            fares.forEach(f -> f.setSeatsAvailable(Math.max(0, f.getSeatsAvailable() - seated)));
        }

        Instant firstDeparture = fares.getFirst().getFlight().getScheduledDeparture();
        Instant bookedAt = stage == DemoBookingStage.FLOWN
                ? firstDeparture.minus(Duration.ofDays(21))
                : Instant.now().minus(Duration.ofHours(6 + booking.getPnr().charAt(0) % 90));
        if (stage != DemoBookingStage.HELD) {
            booking.setCreatedAt(bookedAt);
        }

        switch (stage) {
            case HELD -> booking.setHoldExpiresAt(Instant.now().plus(Duration.ofMinutes(properties.booking().holdMinutes())));
            case EXPIRED -> {
                booking.setStatus(BookingStatus.EXPIRED);
                booking.allCoupons().forEach(c -> c.setStatus(CouponStatus.VOID));
            }
            default -> ticket(booking, bookedAt.plus(Duration.ofMinutes(4)));
        }

        bookingRepository.saveAndFlush(booking);

        switch (stage) {
            case TICKETED_WITH_SEATS -> assignSeats(booking);
            case CHECKED_IN -> {
                assignSeats(booking);
                checkIn(booking, booking.getSegments().getFirst(), CouponStatus.CHECKED_IN);
            }
            case FLOWN -> {
                assignSeats(booking);
                booking.getSegments().forEach(segment -> checkIn(booking, segment, CouponStatus.BOARDED));
            }
            case CANCELLED -> cancel(booking);
            default -> {
            }
        }

        if (booking.getStatus() == BookingStatus.CONFIRMED || stage == DemoBookingStage.CANCELLED) {
            recordPayment(booking, method);
        }
        if (booking.getStatus() == BookingStatus.CONFIRMED && booking.getMilesEarned() > 0) {
            user.creditMiles(booking.getMilesEarned());
        }
        bookingRepository.flush();
        return Optional.of(booking);
    }

    private Optional<FlightFare> findFare(DemoLeg leg) {
        List<Flight> flights = flightRepository
                .findByOriginIataCodeAndDestinationIataCodeAndDepartureDateOrderByScheduledDeparture(
                        leg.origin(), leg.destination(), LocalDate.now().plusDays(leg.dayOffset()));
        if (flights.isEmpty()) {
            return Optional.empty();
        }
        Flight flight = flights.get(Math.floorMod(leg.service(), flights.size()));
        return flight.getFares().stream().filter(f -> f.getFareFamily() == leg.fareFamily()).findFirst();
    }

    private Booking newBooking(User user, TripType tripType, List<FlightFare> fares) {
        Booking booking = new Booking();
        booking.setPnr(uniqueLocator());
        booking.setUser(user);
        booking.setTripType(tripType);
        booking.setCurrency(properties.airline().currency());
        booking.setContactEmail(user.getEmail());
        booking.setContactPhoneCountryCode(user.getPhoneCountryCode());
        booking.setContactPhone(user.getPhoneNumber());
        for (int i = 0; i < fares.size(); i++) {
            FlightFare fare = fares.get(i);
            BookingSegment segment = new BookingSegment();
            segment.setFlight(fare.getFlight());
            segment.setFare(fare);
            segment.setSequence(i + 1);
            segment.setDirection(i == 0 ? SegmentDirection.OUTBOUND : SegmentDirection.INBOUND);
            segment.setFareFamily(fare.getFareFamily());
            segment.setBookingClass(fare.getFareFamily().getBookingClass());
            booking.addSegment(segment);
        }
        return booking;
    }

    private void addPassengers(Booking booking, List<DemoTraveller> travellers) {
        boolean international = booking.getSegments().stream().anyMatch(s -> s.getFlight().isInternational());
        Passenger firstAdult = null;
        int sequence = 1;
        for (DemoTraveller t : travellers) {
            Passenger p = new Passenger();
            p.setSequence(sequence++);
            p.setType(t.type());
            p.setTitle(t.title());
            p.setFirstName(t.firstName());
            p.setLastName(t.lastName());
            p.setDateOfBirth(t.dateOfBirth());
            p.setGender(t.gender());
            p.setNationality("IN");
            p.setFrequentFlyerNumber(t.frequentFlyerNumber());
            if (international) {
                p.setPassportNumber(t.passportNumber());
                p.setPassportIssuingCountry("IN");
                p.setPassportExpiry(LocalDate.now().plusYears(6));
            }
            if (t.type() == PassengerType.ADT && firstAdult == null) {
                firstAdult = p;
            }
            if (t.type() == PassengerType.INF) {
                p.setAccompanyingAdult(firstAdult);
                p.setMealPreference(MealPreference.BBML);
            }
            booking.addPassenger(p);
        }
    }

    private void price(Booking booking, User member) {
        BigDecimal base = BigDecimal.ZERO;
        BigDecimal taxes = BigDecimal.ZERO;
        long miles = 0;
        for (Passenger passenger : booking.getPassengers()) {
            int couponNumber = 1;
            for (BookingSegment segment : booking.getSegments()) {
                PriceBreakdown price = pricingService.price(segment.getFare(), passenger.getType());
                TicketCoupon coupon = new TicketCoupon();
                coupon.setSegment(segment);
                coupon.setCouponNumber(couponNumber++);
                coupon.setBaseFare(price.baseFare());
                coupon.setTaxes(price.taxes());
                passenger.addCoupon(coupon);
                base = base.add(price.baseFare());
                taxes = taxes.add(price.taxes());
                if (member.getLoyaltyNumber().equals(passenger.getFrequentFlyerNumber())) {
                    miles += Math.round(segment.getFlight().getDistanceMiles()
                            * segment.getFareFamily().getMilesEarnPercent() / 100.0);
                }
            }
        }
        booking.setBaseFareTotal(base);
        booking.setTaxTotal(taxes);
        booking.setMilesEarned(miles);
    }

    private void ticket(Booking booking, Instant ticketedAt) {
        for (Passenger passenger : booking.getPassengers()) {
            passenger.setTicketNumber(properties.airline().ticketPrefix() + ReferenceGenerator.digits(10));
            passenger.getCoupons().forEach(c -> c.setStatus(CouponStatus.OPEN));
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setConfirmedAt(ticketedAt);
    }

    private void assignSeats(Booking booking) {
        for (BookingSegment segment : booking.getSegments()) {
            try {
                seatSelectionService.autoAssign(booking, segment, booking.getPassengers());
            } catch (BusinessRuleException fullCabin) {
                // Leave the passengers unseated; they would be seated at the airport.
            }
        }
        bookingRepository.flush();
    }

    private void checkIn(Booking booking, BookingSegment segment, CouponStatus status) {
        int sequence = couponRepository.maxBoardingSequence(segment.getFlight().getId());
        Instant checkedInAt = segment.getFlight().getScheduledDeparture().minus(Duration.ofHours(20));
        for (Passenger passenger : booking.getPassengers()) {
            TicketCoupon coupon = passenger.couponFor(segment).orElseThrow();
            coupon.setStatus(status);
            coupon.setCheckedInAt(checkedInAt.isAfter(Instant.now()) ? Instant.now() : checkedInAt);
            coupon.setBoardingSequence(++sequence);
            coupon.setBoardingGroup(segment.getFareFamily().isPriorityServices() ? 1 : 3);
        }
        bookingRepository.flush();
    }

    private void cancel(Booking booking) {
        CancellationQuote quote = cancellationService.quote(booking);
        booking.allCoupons().forEach(c -> c.setStatus(CouponStatus.REFUNDED));
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(booking.getConfirmedAt().plus(Duration.ofDays(1)));
        booking.setRefundAmount(quote.refundAmount());
    }

    private void recordPayment(Booking booking, PaymentMethod method) {
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setMethod(method);
        payment.setInstrument(switch (method) {
            case CARD -> "Visa •••• 4242";
            case UPI -> "UPI " + booking.getUser().getFirstName().toLowerCase() + "@okhdfcbank";
            case NET_BANKING -> "Net banking - HDFC Bank";
            case WALLET, OTHER -> "Wallet - Paytm";
        });
        payment.setAmount(booking.getTotalAmount());
        payment.setCurrency(booking.getCurrency());
        payment.setTransactionReference("TXN" + ReferenceGenerator.alphanumeric(12));
        payment.setCreatedAt(booking.getConfirmedAt());
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            payment.setRefundedAmount(booking.getRefundAmount());
            payment.setStatus(booking.getRefundAmount().compareTo(booking.getTotalAmount()) >= 0
                    ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED);
        } else {
            payment.setStatus(PaymentStatus.SUCCEEDED);
        }
        paymentRepository.save(payment);
    }

    private String uniqueLocator() {
        String pnr;
        do {
            pnr = ReferenceGenerator.recordLocator();
        } while (bookingRepository.existsByPnr(pnr));
        return pnr;
    }
}
