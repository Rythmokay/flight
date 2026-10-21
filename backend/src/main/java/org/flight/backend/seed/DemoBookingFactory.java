package org.flight.backend.seed;

import org.flight.backend.config.AppProperties;
import org.flight.backend.dto.response.CancellationQuote;
import org.flight.backend.dto.response.PriceBreakdown;
import org.flight.backend.exception.BusinessRuleException;
import org.flight.backend.model.Booking;
import org.flight.backend.model.BookingSegment;
import org.flight.backend.model.Flight;
import org.flight.backend.model.FlightFare;
import org.flight.backend.model.Passenger;
import org.flight.backend.model.Payment;
import org.flight.backend.model.TicketCoupon;
import org.flight.backend.model.User;
import org.flight.backend.model.enums.BookingStatus;
import org.flight.backend.model.enums.CouponStatus;
import org.flight.backend.model.enums.MealPreference;
import org.flight.backend.model.enums.PassengerType;
import org.flight.backend.model.enums.PaymentMethod;
import org.flight.backend.model.enums.PaymentStatus;
import org.flight.backend.model.enums.SegmentDirection;
import org.flight.backend.model.enums.TripType;
import org.flight.backend.repository.BookingRepository;
import org.flight.backend.repository.FlightRepository;
import org.flight.backend.repository.PaymentRepository;
import org.flight.backend.repository.TicketCouponRepository;
import org.flight.backend.service.CancellationService;
import org.flight.backend.service.FarePricingService;
import org.flight.backend.service.SeatSelectionService;
import org.flight.backend.util.ReferenceGenerator;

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

    /**
     * Creates one demo booking and moves it to the given stage (paid, checked in, flown, ...).
     * Returns empty if one of the flights does not exist in the schedule.
     */
    Optional<Booking> create(User user, DemoBookingStage stage, PaymentMethod paymentMethod,
                             List<DemoLeg> legs, List<DemoTraveller> travellers) {
        // 1. Find a fare for every flight in the trip.
        List<FlightFare> fares = new ArrayList<>();
        for (DemoLeg leg : legs) {
            Optional<FlightFare> fare = findFare(leg);
            if (fare.isEmpty()) {
                return Optional.empty();
            }
            fares.add(fare.get());
        }

        // 2. Build the booking with its passengers and prices.
        TripType tripType = legs.size() == 2 ? TripType.ROUND_TRIP : TripType.ONE_WAY;
        Booking booking = newBooking(user, tripType, fares);
        addPassengers(booking, travellers);
        price(booking, user);

        // 3. Take the seats out of the fares' availability (expired and cancelled bookings gave them back).
        if (stage != DemoBookingStage.EXPIRED && stage != DemoBookingStage.CANCELLED) {
            reduceSeatsAvailable(fares, travellers);
        }

        // 4. Hold, expire or ticket the booking, then save it.
        Instant bookedAt = chooseBookingTime(booking, stage, fares);
        if (stage == DemoBookingStage.HELD) {
            int holdMinutes = properties.booking().holdMinutes();
            booking.setHoldExpiresAt(Instant.now().plus(Duration.ofMinutes(holdMinutes)));
        } else if (stage == DemoBookingStage.EXPIRED) {
            booking.setCreatedAt(bookedAt);
            expire(booking);
        } else {
            booking.setCreatedAt(bookedAt);
            ticket(booking, bookedAt.plus(Duration.ofMinutes(4)));
        }
        bookingRepository.saveAndFlush(booking);

        // 5. Move a ticketed booking further along: seats, check-in, flown or cancelled.
        if (stage == DemoBookingStage.TICKETED_WITH_SEATS) {
            assignSeats(booking);
        } else if (stage == DemoBookingStage.CHECKED_IN) {
            assignSeats(booking);
            checkIn(booking, booking.getSegments().getFirst(), CouponStatus.CHECKED_IN);
        } else if (stage == DemoBookingStage.FLOWN) {
            assignSeats(booking);
            for (BookingSegment segment : booking.getSegments()) {
                checkIn(booking, segment, CouponStatus.BOARDED);
            }
        } else if (stage == DemoBookingStage.CANCELLED) {
            cancel(booking);
        }

        // 6. Record the payment and give the member their miles.
        boolean isConfirmed = booking.getStatus() == BookingStatus.CONFIRMED;
        if (isConfirmed || stage == DemoBookingStage.CANCELLED) {
            recordPayment(booking, paymentMethod);
        }
        if (isConfirmed && booking.getMilesEarned() > 0) {
            user.creditMiles(booking.getMilesEarned());
        }
        bookingRepository.flush();
        return Optional.of(booking);
    }

    private void reduceSeatsAvailable(List<FlightFare> fares, List<DemoTraveller> travellers) {
        int seatsNeeded = 0;
        for (DemoTraveller traveller : travellers) {
            if (traveller.type().occupiesSeat()) {
                seatsNeeded++;
            }
        }
        for (FlightFare fare : fares) {
            int seatsLeft = Math.max(0, fare.getSeatsAvailable() - seatsNeeded);
            fare.setSeatsAvailable(seatsLeft);
        }
    }

    /** Flown trips were booked 3 weeks before departure; everything else a few hours to a few days ago. */
    private Instant chooseBookingTime(Booking booking, DemoBookingStage stage, List<FlightFare> fares) {
        if (stage == DemoBookingStage.FLOWN) {
            Instant firstDeparture = fares.getFirst().getFlight().getScheduledDeparture();
            return firstDeparture.minus(Duration.ofDays(21));
        }
        // Use the booking reference to pick a different number of hours for each booking.
        int hoursAgo = 6 + booking.getPnr().charAt(0) % 90;
        return Instant.now().minus(Duration.ofHours(hoursAgo));
    }

    private void expire(Booking booking) {
        booking.setStatus(BookingStatus.EXPIRED);
        for (TicketCoupon coupon : booking.allCoupons()) {
            coupon.setStatus(CouponStatus.VOID);
        }
    }

    private Optional<FlightFare> findFare(DemoLeg leg) {
        List<Flight> flights = flightRepository
                .findByOriginIataCodeAndDestinationIataCodeAndDepartureDateOrderByScheduledDeparture(
                        leg.origin(), leg.destination(), LocalDate.now().plusDays(leg.daysFromToday()));
        if (flights.isEmpty()) {
            return Optional.empty();
        }
        // If the route has fewer flights that day, wrap around (flight 3 of 2 becomes flight 1).
        int flightIndex = leg.flightOfTheDay() % flights.size();
        Flight flight = flights.get(flightIndex);
        for (FlightFare fare : flight.getFares()) {
            if (fare.getFareFamily() == leg.fareFamily()) {
                return Optional.of(fare);
            }
        }
        return Optional.empty();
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
        for (int index = 0; index < fares.size(); index++) {
            FlightFare fare = fares.get(index);
            BookingSegment segment = new BookingSegment();
            segment.setFlight(fare.getFlight());
            segment.setFare(fare);
            segment.setSequence(index + 1);
            segment.setDirection(index == 0 ? SegmentDirection.OUTBOUND : SegmentDirection.INBOUND);
            segment.setFareFamily(fare.getFareFamily());
            segment.setBookingClass(fare.getFareFamily().getBookingClass());
            booking.addSegment(segment);
        }
        return booking;
    }

    private void addPassengers(Booking booking, List<DemoTraveller> travellers) {
        // International trips need passport details.
        boolean international = false;
        for (BookingSegment segment : booking.getSegments()) {
            if (segment.getFlight().isInternational()) {
                international = true;
            }
        }
        Passenger firstAdult = null;
        int sequence = 1;
        for (DemoTraveller traveller : travellers) {
            Passenger passenger = new Passenger();
            passenger.setSequence(sequence++);
            passenger.setType(traveller.type());
            passenger.setTitle(traveller.title());
            passenger.setFirstName(traveller.firstName());
            passenger.setLastName(traveller.lastName());
            passenger.setDateOfBirth(traveller.dateOfBirth());
            passenger.setGender(traveller.gender());
            passenger.setNationality("IN");
            passenger.setFrequentFlyerNumber(traveller.frequentFlyerNumber());
            if (international) {
                passenger.setPassportNumber(traveller.passportNumber());
                passenger.setPassportIssuingCountry("IN");
                passenger.setPassportExpiry(LocalDate.now().plusYears(6));
            }
            if (traveller.type() == PassengerType.ADT && firstAdult == null) {
                firstAdult = passenger;
            }
            // An infant travels on the lap of the first adult.
            if (traveller.type() == PassengerType.INF) {
                passenger.setAccompanyingAdult(firstAdult);
                passenger.setMealPreference(MealPreference.BBML);
            }
            booking.addPassenger(passenger);
        }
    }

    /** Creates one ticket coupon per passenger per flight, and adds up the fares, taxes and miles. */
    private void price(Booking booking, User member) {
        BigDecimal baseFareTotal = BigDecimal.ZERO;
        BigDecimal taxTotal = BigDecimal.ZERO;
        long milesEarned = 0;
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
                baseFareTotal = baseFareTotal.add(price.baseFare());
                taxTotal = taxTotal.add(price.taxes());

                // Only the member themself earns miles, not the people travelling with them.
                boolean isMember = member.getLoyaltyNumber().equals(passenger.getFrequentFlyerNumber());
                if (isMember) {
                    int distance = segment.getFlight().getDistanceMiles();
                    int earnPercent = segment.getFareFamily().getMilesEarnPercent();
                    milesEarned += Math.round(distance * earnPercent / 100.0);
                }
            }
        }
        booking.setBaseFareTotal(baseFareTotal);
        booking.setTaxTotal(taxTotal);
        booking.setMilesEarned(milesEarned);
    }

    private void ticket(Booking booking, Instant ticketedAt) {
        for (Passenger passenger : booking.getPassengers()) {
            passenger.setTicketNumber(properties.airline().ticketPrefix() + ReferenceGenerator.digits(10));
            for (TicketCoupon coupon : passenger.getCoupons()) {
                coupon.setStatus(CouponStatus.OPEN);
            }
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setConfirmedAt(ticketedAt);
    }

    private void assignSeats(Booking booking) {
        for (BookingSegment segment : booking.getSegments()) {
            try {
                seatSelectionService.assignFreeSeats(segment, booking.getPassengers());
            } catch (BusinessRuleException cabinIsFull) {
                // No free seats left: leave the passengers unseated, as the airport would seat them.
            }
        }
        bookingRepository.flush();
    }

    /** Checks everyone in for one flight. Use status BOARDED for flights that have already flown. */
    private void checkIn(Booking booking, BookingSegment segment, CouponStatus status) {
        // Boarding numbers continue from the last passenger already checked in on this flight.
        int lastBoardingNumber = couponRepository.maxBoardingSequence(segment.getFlight().getId());

        // Pretend they checked in 20 hours before departure (but never in the future).
        Instant checkedInAt = segment.getFlight().getScheduledDeparture().minus(Duration.ofHours(20));
        if (checkedInAt.isAfter(Instant.now())) {
            checkedInAt = Instant.now();
        }
        int boardingGroup = segment.getFareFamily().hasPriorityServices() ? 1 : 3;

        for (Passenger passenger : booking.getPassengers()) {
            TicketCoupon coupon = passenger.couponFor(segment).orElseThrow();
            lastBoardingNumber++;
            coupon.setStatus(status);
            coupon.setCheckedInAt(checkedInAt);
            coupon.setBoardingSequence(lastBoardingNumber);
            coupon.setBoardingGroup(boardingGroup);
        }
        bookingRepository.flush();
    }

    private void cancel(Booking booking) {
        CancellationQuote quote = cancellationService.quote(booking);
        for (TicketCoupon coupon : booking.allCoupons()) {
            coupon.setStatus(CouponStatus.REFUNDED);
        }
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(booking.getConfirmedAt().plus(Duration.ofDays(1)));
        booking.setRefundAmount(quote.refundAmount());
    }

    private void recordPayment(Booking booking, PaymentMethod paymentMethod) {
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setMethod(paymentMethod);
        payment.setInstrument(describePaymentInstrument(booking, paymentMethod));
        payment.setAmount(booking.getTotalAmount());
        payment.setCurrency(booking.getCurrency());
        payment.setTransactionReference("TXN" + ReferenceGenerator.alphanumeric(12));
        payment.setCreatedAt(booking.getConfirmedAt());
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            payment.setRefundedAmount(booking.getRefundAmount());
            boolean fullyRefunded = booking.getRefundAmount().compareTo(booking.getTotalAmount()) >= 0;
            if (fullyRefunded) {
                payment.setStatus(PaymentStatus.REFUNDED);
            } else {
                payment.setStatus(PaymentStatus.PARTIALLY_REFUNDED);
            }
        } else {
            payment.setStatus(PaymentStatus.SUCCEEDED);
        }
        paymentRepository.save(payment);
    }

    /** The text shown on the booking for how it was paid, e.g. "Visa •••• 4242". */
    private String describePaymentInstrument(Booking booking, PaymentMethod paymentMethod) {
        if (paymentMethod == PaymentMethod.CARD) {
            return "Visa •••• 4242";
        }
        if (paymentMethod == PaymentMethod.UPI) {
            return "UPI " + booking.getUser().getFirstName().toLowerCase() + "@okhdfcbank";
        }
        if (paymentMethod == PaymentMethod.NET_BANKING) {
            return "Net banking - HDFC Bank";
        }
        return "Wallet - Paytm";
    }

    /** Makes a new booking reference (PNR), trying again in the rare case it is already used. */
    private String uniqueLocator() {
        String pnr;
        do {
            pnr = ReferenceGenerator.recordLocator();
        } while (bookingRepository.existsByPnr(pnr));
        return pnr;
    }
}
