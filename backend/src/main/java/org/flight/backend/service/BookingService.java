package org.flight.backend.service;

import org.flight.backend.config.AppProperties;
import org.flight.backend.dto.request.CreateBookingRequest;
import org.flight.backend.dto.request.PassengerRequest;
import org.flight.backend.dto.response.BookingListItem;
import org.flight.backend.dto.response.BookingResponse;
import org.flight.backend.dto.response.PriceBreakdown;
import org.flight.backend.exception.BusinessRuleException;
import org.flight.backend.exception.ResourceNotFoundException;
import org.flight.backend.model.Booking;
import org.flight.backend.model.BookingSegment;
import org.flight.backend.model.Flight;
import org.flight.backend.model.FlightFare;
import org.flight.backend.model.Passenger;
import org.flight.backend.model.Payment;
import org.flight.backend.model.TicketCoupon;
import org.flight.backend.model.User;
import org.flight.backend.model.enums.PassengerType;
import org.flight.backend.model.enums.SegmentDirection;
import org.flight.backend.model.enums.TripType;
import org.flight.backend.repository.BookingRepository;
import org.flight.backend.repository.FlightFareRepository;
import org.flight.backend.util.ReferenceGenerator;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {

    /** Minimum time between landing on the outbound and departing on the return flight. */
    private static final Duration MINIMUM_STAY = Duration.ofHours(2);

    private final BookingRepository bookingRepository;
    private final FlightFareRepository fareRepository;
    private final FarePricingService pricingService;
    private final PassengerValidator passengerValidator;
    private final BookingMapper bookingMapper;
    private final UserService userService;
    private final PaymentService paymentService;
    private final AppProperties properties;

    public BookingService(BookingRepository bookingRepository, FlightFareRepository fareRepository,
                          FarePricingService pricingService, PassengerValidator passengerValidator,
                          BookingMapper bookingMapper, UserService userService, PaymentService paymentService,
                          AppProperties properties) {
        this.bookingRepository = bookingRepository;
        this.fareRepository = fareRepository;
        this.pricingService = pricingService;
        this.passengerValidator = passengerValidator;
        this.bookingMapper = bookingMapper;
        this.userService = userService;
        this.paymentService = paymentService;
        this.properties = properties;
    }

    @Transactional
    public BookingResponse create(Long userId, CreateBookingRequest request) {
        List<FlightFare> fares = loadFares(request);
        List<Flight> flights = fares.stream().map(FlightFare::getFlight).toList();
        validateItinerary(request.tripType(), flights);
        passengerValidator.validate(request.passengers(), flights, properties.booking().maxPassengers());

        // Infants sit on a lap, so they don't need a seat of their own.
        int seatsRequired = 0;
        for (PassengerRequest passenger : request.passengers()) {
            if (passenger.type().occupiesSeat()) {
                seatsRequired++;
            }
        }
        for (FlightFare fare : fares) {
            if (fare.getSeatsAvailable() < seatsRequired) {
                throw new BusinessRuleException("FARE_SOLD_OUT", "The " + fare.getFareFamily().getDisplayName()
                        + " fare on " + fare.getFlight().getDisplayFlightNumber()
                        + " is no longer available for " + seatsRequired + " passenger(s). Please choose another fare.",
                        HttpStatus.CONFLICT);
            }
            fare.reserve(seatsRequired);
        }

        User user = userService.getById(userId);
        Booking booking = new Booking();
        booking.setPnr(nextRecordLocator());
        booking.setUser(user);
        booking.setTripType(request.tripType());
        booking.setCurrency(properties.airline().currency());
        booking.setContactEmail(request.contact().email().trim().toLowerCase());
        booking.setContactPhoneCountryCode(request.contact().phoneCountryCode());
        booking.setContactPhone(request.contact().phoneNumber());
        booking.setHoldExpiresAt(Instant.now().plus(properties.booking().holdMinutes(), ChronoUnit.MINUTES));

        List<BookingSegment> segments = new ArrayList<>();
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
            segments.add(segment);
        }

        List<Passenger> passengers = new ArrayList<>();
        for (int i = 0; i < request.passengers().size(); i++) {
            Passenger passenger = toPassenger(request.passengers().get(i), i + 1);
            booking.addPassenger(passenger);
            passengers.add(passenger);
        }
        for (int i = 0; i < request.passengers().size(); i++) {
            Integer adultIndex = request.passengers().get(i).accompanyingAdultIndex();
            if (passengers.get(i).getType() == PassengerType.INF && adultIndex != null) {
                passengers.get(i).setAccompanyingAdult(passengers.get(adultIndex));
            }
        }

        priceCoupons(booking, segments, passengers, user.getLoyaltyNumber());
        bookingRepository.save(booking);
        try {
            bookingRepository.flush();
        } catch (OptimisticLockingFailureException ex) {
            throw new BusinessRuleException("INVENTORY_CHANGED",
                    "Seat availability changed while you were booking. Please search again.", HttpStatus.CONFLICT);
        }
        return bookingMapper.toResponse(booking, null);
    }

    @Transactional(readOnly = true)
    public List<BookingListItem> listForUser(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(bookingMapper::toListItem)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookingResponse toResponse(Booking booking) {
        Payment payment = paymentService.latestSettledPayment(booking).orElse(null);
        return bookingMapper.toResponse(booking, payment);
    }

    private List<FlightFare> loadFares(CreateBookingRequest request) {
        int expectedSegments = request.tripType() == TripType.ROUND_TRIP ? 2 : 1;
        if (request.fareIds().size() != expectedSegments) {
            throw new BusinessRuleException("SEGMENT_COUNT", request.tripType() == TripType.ROUND_TRIP
                    ? "Select both an outbound and a return flight"
                    : "Select one flight for a one-way journey");
        }
        return request.fareIds().stream()
                .map(fareId -> fareRepository.findWithFlightById(fareId)
                        .orElseThrow(() -> ResourceNotFoundException.of("Fare", fareId)))
                .toList();
    }

    private void validateItinerary(TripType tripType, List<Flight> flights) {
        Instant salesClose = Instant.now().plus(FlightSearchService.SALES_CUTOFF);
        for (Flight flight : flights) {
            if (flight.getScheduledDeparture().isBefore(salesClose)) {
                throw new BusinessRuleException("SALES_CLOSED", "Online sales for " + flight.getDisplayFlightNumber()
                        + " have closed. Please choose a later flight.");
            }
        }
        if (tripType == TripType.ROUND_TRIP) {
            Flight outbound = flights.get(0);
            Flight inbound = flights.get(1);
            boolean reverseRoute = outbound.getOrigin().getIataCode().equals(inbound.getDestination().getIataCode())
                    && outbound.getDestination().getIataCode().equals(inbound.getOrigin().getIataCode());
            if (!reverseRoute) {
                throw new BusinessRuleException("ROUTE_MISMATCH", "The return flight must operate on the reverse route");
            }
            if (inbound.getScheduledDeparture().isBefore(outbound.getScheduledArrival().plus(MINIMUM_STAY))) {
                throw new BusinessRuleException("RETURN_TOO_EARLY",
                        "Your return flight must depart at least 2 hours after your outbound flight lands");
            }
        }
    }

    private Passenger toPassenger(PassengerRequest request, int sequence) {
        Passenger passenger = new Passenger();
        passenger.setSequence(sequence);
        passenger.setType(request.type());
        passenger.setTitle(request.title());
        passenger.setFirstName(request.firstName().trim());
        passenger.setLastName(request.lastName().trim());
        passenger.setDateOfBirth(request.dateOfBirth());
        passenger.setGender(request.gender());
        passenger.setNationality(request.nationality());
        passenger.setPassportNumber(request.passportNumber() == null ? null : request.passportNumber().toUpperCase());
        passenger.setPassportExpiry(request.passportExpiry());
        passenger.setPassportIssuingCountry(request.passportIssuingCountry());
        passenger.setFrequentFlyerNumber(request.frequentFlyerNumber());
        if (request.mealPreference() != null) {
            passenger.setMealPreference(request.mealPreference());
        }
        if (request.specialAssistance() != null) {
            passenger.setSpecialAssistance(request.specialAssistance());
        }
        return passenger;
    }

    /**
     * Prices every flight coupon and works out the miles the booking member will earn. Miles accrue only
     * to passengers whose frequent flyer number matches the member's Rythm Miles number.
     */
    private void priceCoupons(Booking booking, List<BookingSegment> segments, List<Passenger> passengers,
                              String memberLoyaltyNumber) {
        BigDecimal baseTotal = BigDecimal.ZERO;
        BigDecimal taxTotal = BigDecimal.ZERO;
        long miles = 0;

        for (Passenger passenger : passengers) {
            int couponNumber = 1;
            for (BookingSegment segment : segments) {
                PriceBreakdown price = pricingService.price(segment.getFare(), passenger.getType());
                TicketCoupon coupon = new TicketCoupon();
                coupon.setSegment(segment);
                coupon.setCouponNumber(couponNumber++);
                coupon.setBaseFare(price.baseFare());
                coupon.setTaxes(price.taxes());
                passenger.addCoupon(coupon);

                baseTotal = baseTotal.add(price.baseFare());
                taxTotal = taxTotal.add(price.taxes());
                if (memberLoyaltyNumber.equalsIgnoreCase(passenger.getFrequentFlyerNumber())) {
                    miles += Math.round(segment.getFlight().getDistanceMiles()
                            * segment.getFareFamily().getMilesEarnPercent() / 100.0);
                }
            }
        }
        booking.setBaseFareTotal(baseTotal);
        booking.setTaxTotal(taxTotal);
        booking.setMilesEarned(miles);
    }

    private String nextRecordLocator() {
        String pnr;
        do {
            pnr = ReferenceGenerator.recordLocator();
        } while (bookingRepository.existsByPnr(pnr));
        return pnr;
    }
}
