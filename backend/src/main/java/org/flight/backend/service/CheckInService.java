package org.flight.backend.service;

import org.flight.backend.dto.request.CheckInRetrieveRequest;
import org.flight.backend.dto.request.CheckInSubmitRequest;
import org.flight.backend.dto.response.BoardingPassResponse;
import org.flight.backend.dto.response.CheckInOverview;
import org.flight.backend.dto.response.CheckInPassenger;
import org.flight.backend.dto.response.CheckInSegment;
import org.flight.backend.exception.BusinessRuleException;
import org.flight.backend.exception.ResourceNotFoundException;
import org.flight.backend.model.Booking;
import org.flight.backend.model.BookingSegment;
import org.flight.backend.model.CabinLayout;
import org.flight.backend.model.Flight;
import org.flight.backend.model.Passenger;
import org.flight.backend.model.TicketCoupon;
import org.flight.backend.model.enums.BookingStatus;
import org.flight.backend.model.enums.CabinClass;
import org.flight.backend.model.enums.CouponStatus;
import org.flight.backend.model.enums.PassengerType;
import org.flight.backend.model.enums.SpecialAssistance;
import org.flight.backend.repository.FlightRepository;
import org.flight.backend.repository.TicketCouponRepository;
import org.flight.backend.util.BarcodeEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Online check-in: shows which flights can be checked in, checks passengers in and builds boarding passes.
 */
@Service
public class CheckInService {

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd MMM, HH:mm", Locale.ENGLISH);

    /** Boarding starts this long before departure (wide-body aircraft board earlier). */
    private static final Duration BOARDING_TIME_NARROW_BODY = Duration.ofMinutes(45);
    private static final Duration BOARDING_TIME_WIDE_BODY = Duration.ofMinutes(60);
    private static final Duration GATE_CLOSES_BEFORE_DEPARTURE = Duration.ofMinutes(15);

    private final BookingAccessService bookingAccessService;
    private final CheckInPolicy checkInPolicy;
    private final SeatSelectionService seatSelectionService;
    private final TicketCouponRepository ticketCouponRepository;
    private final FlightRepository flightRepository;
    private final FlightMapper flightMapper;
    private final BarcodeEncoder barcodeEncoder;

    public CheckInService(BookingAccessService bookingAccessService, CheckInPolicy checkInPolicy,
                          SeatSelectionService seatSelectionService, TicketCouponRepository ticketCouponRepository,
                          FlightRepository flightRepository, FlightMapper flightMapper, BarcodeEncoder barcodeEncoder) {
        this.bookingAccessService = bookingAccessService;
        this.checkInPolicy = checkInPolicy;
        this.seatSelectionService = seatSelectionService;
        this.ticketCouponRepository = ticketCouponRepository;
        this.flightRepository = flightRepository;
        this.flightMapper = flightMapper;
        this.barcodeEncoder = barcodeEncoder;
    }

    /** Finds a booking by reference + last name and shows, flight by flight, whether check-in is open. */
    @Transactional(readOnly = true)
    public CheckInOverview getCheckInOverview(CheckInRetrieveRequest request) {
        Booking booking = bookingAccessService.findBooking(request.pnr(), null, request.lastName());
        checkBookingIsTicketed(booking);

        Instant now = Instant.now();
        List<CheckInSegment> flights = new ArrayList<>();
        for (BookingSegment segment : booking.getSegments()) {
            flights.add(toCheckInSegment(booking, segment, now));
        }
        return new CheckInOverview(booking.getPnr(), booking.getStatus(), flights);
    }

    /** Checks the selected passengers in for one flight and returns their boarding passes. */
    @Transactional
    public List<BoardingPassResponse> checkIn(String pnr, Long segmentId, CheckInSubmitRequest request) {
        Booking booking = bookingAccessService.findBooking(pnr, null, request.lastName());
        checkBookingIsTicketed(booking);
        BookingSegment segment = findSegment(booking, segmentId);
        Flight flight = segment.getFlight();

        Instant now = Instant.now();
        if (!checkInPolicy.isOpen(flight, now)) {
            throw new BusinessRuleException("CHECK_IN_CLOSED", explainCheckInWindow(flight, now));
        }

        List<Passenger> passengersToCheckIn = findPassengersToCheckIn(booking, request.passengerIds());

        // Lock the flight so two check-ins at the same moment can't get the same seat or boarding number.
        flightRepository.lockById(flight.getId());
        seatSelectionService.assignFreeSeats(segment, passengersToCheckIn);

        int lastBoardingNumber = ticketCouponRepository.maxBoardingSequence(flight.getId());
        for (Passenger passenger : passengersToCheckIn) {
            TicketCoupon coupon = findCoupon(passenger, segment);
            if (isCheckedIn(coupon)) {
                continue; // already checked in earlier
            }
            if (coupon.getStatus() != CouponStatus.OPEN) {
                throw new BusinessRuleException("COUPON_NOT_OPEN", "The ticket for " + passenger.getFirstName()
                        + " " + passenger.getLastName() + " is not valid for check-in");
            }
            lastBoardingNumber++;
            coupon.setStatus(CouponStatus.CHECKED_IN);
            coupon.setCheckedInAt(now);
            coupon.setBoardingSequence(lastBoardingNumber);
            coupon.setBoardingGroup(getBoardingGroup(segment, coupon, passenger));
        }

        // Infants travel on a lap, so they appear on their adult's boarding pass instead of their own.
        List<BoardingPassResponse> boardingPasses = new ArrayList<>();
        for (Passenger passenger : passengersToCheckIn) {
            if (passenger.getType() != PassengerType.INF) {
                boardingPasses.add(toBoardingPass(booking, segment, passenger));
            }
        }
        return boardingPasses;
    }

    /** Boarding passes for everyone already checked in on the booking. */
    @Transactional(readOnly = true)
    public List<BoardingPassResponse> getBoardingPasses(String pnr, String lastName) {
        Booking booking = bookingAccessService.findBooking(pnr, null, lastName);
        List<BoardingPassResponse> boardingPasses = new ArrayList<>();
        for (BookingSegment segment : booking.getSegments()) {
            for (Passenger passenger : booking.getPassengers()) {
                boolean isInfant = passenger.getType() == PassengerType.INF;
                if (!isInfant && isCheckedIn(findCoupon(passenger, segment))) {
                    boardingPasses.add(toBoardingPass(booking, segment, passenger));
                }
            }
        }
        return boardingPasses;
    }

    // ------------------------------------------------------------------
    // Rules
    // ------------------------------------------------------------------

    /**
     * The passengers the customer selected, plus any infant travelling on a selected adult's lap.
     * An infant can never be checked in without their adult.
     */
    private List<Passenger> findPassengersToCheckIn(Booking booking, List<Long> selectedPassengerIds) {
        List<Passenger> passengersToCheckIn = new ArrayList<>();
        for (Passenger passenger : booking.getPassengers()) {
            if (selectedPassengerIds.contains(passenger.getId())) {
                passengersToCheckIn.add(passenger);
            }
        }
        if (passengersToCheckIn.size() != selectedPassengerIds.size()) {
            throw new ResourceNotFoundException("One or more selected passengers are not on this booking");
        }

        // Add infants whose adult was selected.
        for (Passenger passenger : booking.getPassengers()) {
            boolean isInfant = passenger.getType() == PassengerType.INF;
            Passenger adult = passenger.getAccompanyingAdult();
            if (isInfant && adult != null && passengersToCheckIn.contains(adult) && !passengersToCheckIn.contains(passenger)) {
                passengersToCheckIn.add(passenger);
            }
        }

        // Every infant in the list must have their adult in the list too.
        for (Passenger passenger : passengersToCheckIn) {
            boolean isInfant = passenger.getType() == PassengerType.INF;
            if (isInfant && !passengersToCheckIn.contains(passenger.getAccompanyingAdult())) {
                throw new BusinessRuleException("INFANT_WITHOUT_ADULT", "Infants must be checked in with their accompanying adult");
            }
        }
        return passengersToCheckIn;
    }

    /**
     * Boarding group printed on the boarding pass:
     * group 1 = business, priority fares and passengers needing assistance;
     * group 2 = economy seats in the back half; group 3 = economy seats in the front half.
     */
    private int getBoardingGroup(BookingSegment segment, TicketCoupon coupon, Passenger passenger) {
        boolean hasPriority = segment.getFareFamily().hasPriorityServices();
        boolean needsAssistance = passenger.getSpecialAssistance() != SpecialAssistance.NONE;
        if (hasPriority || needsAssistance) {
            return 1;
        }
        if (coupon.getSeatNumber() == null) {
            return 3;
        }
        CabinLayout economyCabin = segment.getFlight().getAircraftType().layoutFor(CabinClass.ECONOMY);
        int seatRow = Integer.parseInt(coupon.getSeatNumber().replaceAll("[^0-9]", "")); // "14C" -> 14
        int middleRow = (economyCabin.firstRow() + economyCabin.lastRow()) / 2;
        return seatRow > middleRow ? 2 : 3;
    }

    private void checkBookingIsTicketed(Booking booking) {
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return;
        }
        String message = switch (booking.getStatus()) {
            case HELD -> "This booking has not been paid for yet. Complete payment to check in.";
            case CANCELLED -> "This booking has been cancelled.";
            case EXPIRED -> "This booking has expired.";
            default -> "This booking is not eligible for check-in.";
        };
        throw new BusinessRuleException("NOT_TICKETED", message);
    }

    /** Tells the customer when check-in opens, or that it has closed. */
    private String explainCheckInWindow(Flight flight, Instant now) {
        Instant opensAt = checkInPolicy.opensAt(flight);
        if (now.isBefore(opensAt)) {
            ZoneId airportTimeZone = flight.getOrigin().zoneId();
            return "Online check-in opens " + DATE_TIME_FORMAT.format(opensAt.atZone(airportTimeZone))
                    + " (local time), 48 hours before departure.";
        }
        return "Online check-in for this flight has closed. Please proceed to the airport check-in counter.";
    }

    // ------------------------------------------------------------------
    // Building responses
    // ------------------------------------------------------------------

    private CheckInSegment toCheckInSegment(Booking booking, BookingSegment segment, Instant now) {
        Flight flight = segment.getFlight();
        boolean checkInOpen = checkInPolicy.isOpen(flight, now);

        List<CheckInPassenger> passengers = new ArrayList<>();
        for (Passenger passenger : booking.getPassengers()) {
            if (passenger.getType() == PassengerType.INF) {
                continue; // shown together with their adult
            }
            TicketCoupon coupon = findCoupon(passenger, segment);
            Passenger infant = findInfantOf(booking, passenger);
            String infantName = infant == null ? null : infant.getFirstName() + " " + infant.getLastName();
            String fullName = passenger.getTitle() + " " + passenger.getFirstName() + " " + passenger.getLastName();

            passengers.add(new CheckInPassenger(passenger.getId(), fullName, passenger.getType(),
                    coupon.getSeatNumber(), coupon.getStatus(), isCheckedIn(coupon), infantName));
        }

        String message = checkInOpen ? null : explainCheckInWindow(flight, now);
        return new CheckInSegment(segment.getId(), flightMapper.toSummary(flight), segment.getFareFamily().getDisplayName(),
                checkInPolicy.opensAt(flight), checkInPolicy.closesAt(flight), checkInOpen, message, passengers);
    }

    private BoardingPassResponse toBoardingPass(Booking booking, BookingSegment segment, Passenger passenger) {
        TicketCoupon coupon = findCoupon(passenger, segment);
        Flight flight = segment.getFlight();
        ZoneId airportTimeZone = flight.getOrigin().zoneId();
        Instant departure = flight.getEffectiveDeparture();

        Duration boardingTime = flight.getAircraftType().isWideBody() ? BOARDING_TIME_WIDE_BODY : BOARDING_TIME_NARROW_BODY;
        LocalDateTime boardingStarts = LocalDateTime.ofInstant(departure.minus(boardingTime), airportTimeZone);
        LocalDateTime gateCloses = LocalDateTime.ofInstant(departure.minus(GATE_CLOSES_BEFORE_DEPARTURE), airportTimeZone);

        // Special service codes printed on the pass, e.g. "AVML WCHR INFT".
        List<String> specialServices = new ArrayList<>();
        if (passenger.getMealPreference().getSsrCode() != null) {
            specialServices.add(passenger.getMealPreference().getSsrCode());
        }
        if (passenger.getSpecialAssistance() != SpecialAssistance.NONE) {
            specialServices.add(passenger.getSpecialAssistance().name());
        }
        Passenger infant = findInfantOf(booking, passenger);
        if (infant != null) {
            specialServices.add("INFT");
        }
        String infantName = infant == null ? null : infant.getFirstName() + " " + infant.getLastName();
        int boardingGroup = coupon.getBoardingGroup() == null ? 3 : coupon.getBoardingGroup();

        return new BoardingPassResponse(
                booking.getPnr(),
                passenger.getReservationName(),
                passenger.getTicketNumber(),
                passenger.getFrequentFlyerNumber(),
                flightMapper.toSummary(flight),
                segment.getFareFamily().getCabin(),
                segment.getFareFamily().getDisplayName(),
                coupon.getSeatNumber(),
                boardingGroup,
                coupon.getBoardingSequence(),
                boardingStarts,
                gateCloses,
                segment.getFareFamily().hasPriorityServices(),
                segment.getFareFamily().hasLoungeAccess(),
                infantName,
                String.join(" ", specialServices),
                barcodeEncoder.encode(passenger, segment, coupon));
    }

    // ------------------------------------------------------------------
    // Small helpers
    // ------------------------------------------------------------------

    private boolean isCheckedIn(TicketCoupon coupon) {
        return coupon.getStatus() == CouponStatus.CHECKED_IN || coupon.getStatus() == CouponStatus.BOARDED;
    }

    /** The infant travelling on this adult's lap, or null if there is none. */
    private Passenger findInfantOf(Booking booking, Passenger adult) {
        for (Passenger passenger : booking.getPassengers()) {
            Passenger infantsAdult = passenger.getAccompanyingAdult();
            if (infantsAdult != null && infantsAdult.getId().equals(adult.getId())) {
                return passenger;
            }
        }
        return null;
    }

    private TicketCoupon findCoupon(Passenger passenger, BookingSegment segment) {
        return passenger.couponFor(segment)
                .orElseThrow(() -> ResourceNotFoundException.of("Coupon for segment", segment.getId()));
    }

    private BookingSegment findSegment(Booking booking, Long segmentId) {
        for (BookingSegment segment : booking.getSegments()) {
            if (segment.getId().equals(segmentId)) {
                return segment;
            }
        }
        throw ResourceNotFoundException.of("Segment", segmentId);
    }
}
