package org.flight.backend.checkin;

import org.flight.backend.booking.BookingAccessService;
import org.flight.backend.booking.model.*;
import org.flight.backend.booking.TicketCouponRepository;
import org.flight.backend.checkin.dto.*;
import org.flight.backend.common.exception.BusinessRuleException;
import org.flight.backend.common.exception.ResourceNotFoundException;
import org.flight.backend.common.model.PassengerType;
import org.flight.backend.flight.FlightMapper;
import org.flight.backend.flight.FlightRepository;
import org.flight.backend.flight.model.CabinClass;
import org.flight.backend.flight.model.CabinLayout;
import org.flight.backend.flight.model.Flight;
import org.flight.backend.seat.SeatSelectionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class CheckInService {

    private static final DateTimeFormatter WINDOW_FORMAT = DateTimeFormatter.ofPattern("dd MMM, HH:mm", Locale.ENGLISH);

    private final BookingAccessService accessService;
    private final CheckInPolicy policy;
    private final SeatSelectionService seatSelectionService;
    private final TicketCouponRepository couponRepository;
    private final FlightMapper flightMapper;
    private final BarcodeEncoder barcodeEncoder;
    private final FlightRepository flightRepository;

    public CheckInService(BookingAccessService accessService, CheckInPolicy policy,
                          SeatSelectionService seatSelectionService, TicketCouponRepository couponRepository,
                          FlightMapper flightMapper, BarcodeEncoder barcodeEncoder, FlightRepository flightRepository) {
        this.accessService = accessService;
        this.policy = policy;
        this.seatSelectionService = seatSelectionService;
        this.couponRepository = couponRepository;
        this.flightMapper = flightMapper;
        this.barcodeEncoder = barcodeEncoder;
        this.flightRepository = flightRepository;
    }

    @Transactional(readOnly = true)
    public CheckInOverview retrieve(CheckInRetrieveRequest request) {
        Booking booking = accessService.resolve(request.pnr(), null, request.lastName());
        requireTicketed(booking);
        Instant now = Instant.now();
        List<CheckInSegment> segments = booking.getSegments().stream()
                .map(segment -> toSegment(booking, segment, now))
                .toList();
        return new CheckInOverview(booking.getPnr(), booking.getStatus(), segments);
    }

    @Transactional
    public List<BoardingPassResponse> checkIn(String pnr, Long segmentId, CheckInSubmitRequest request) {
        Booking booking = accessService.resolve(pnr, null, request.lastName());
        requireTicketed(booking);
        BookingSegment segment = findSegment(booking, segmentId);
        Flight flight = segment.getFlight();

        if (!policy.isOpen(flight, Instant.now())) {
            throw new BusinessRuleException("CHECK_IN_CLOSED", windowMessage(flight, Instant.now()));
        }

        Set<Long> requested = new HashSet<>(request.passengerIds());
        List<Passenger> selected = booking.getPassengers().stream()
                .filter(p -> requested.contains(p.getId()))
                .toList();
        if (selected.size() != requested.size()) {
            throw new ResourceNotFoundException("One or more selected passengers are not on this booking");
        }

        // Infants are checked in together with the adult they travel with.
        List<Passenger> toCheckIn = new ArrayList<>(selected);
        booking.getPassengers().stream()
                .filter(p -> p.getType() == PassengerType.INF && p.getAccompanyingAdult() != null)
                .filter(p -> requested.contains(p.getAccompanyingAdult().getId()) && !requested.contains(p.getId()))
                .forEach(toCheckIn::add);
        boolean unaccompaniedInfant = toCheckIn.stream()
                .filter(p -> p.getType() == PassengerType.INF)
                .anyMatch(p -> !toCheckIn.contains(p.getAccompanyingAdult()));
        if (unaccompaniedInfant) {
            throw new BusinessRuleException("INFANT_WITHOUT_ADULT", "Infants must be checked in with their accompanying adult");
        }

        // Serialise check-ins per flight so seat auto-assignment and boarding sequence numbers stay unique.
        flightRepository.lockById(flight.getId());
        seatSelectionService.autoAssign(booking, segment, toCheckIn);

        int sequence = couponRepository.maxBoardingSequence(flight.getId());
        Instant now = Instant.now();
        for (Passenger passenger : toCheckIn) {
            TicketCoupon coupon = passenger.couponFor(segment).orElseThrow();
            if (coupon.getStatus() == CouponStatus.CHECKED_IN || coupon.getStatus() == CouponStatus.BOARDED) {
                continue;
            }
            if (coupon.getStatus() != CouponStatus.OPEN) {
                throw new BusinessRuleException("COUPON_NOT_OPEN", "The ticket for " + passenger.getFirstName()
                        + " " + passenger.getLastName() + " is not valid for check-in");
            }
            coupon.setStatus(CouponStatus.CHECKED_IN);
            coupon.setCheckedInAt(now);
            coupon.setBoardingSequence(++sequence);
            coupon.setBoardingGroup(boardingGroupFor(segment, coupon, passenger));
        }

        return toCheckIn.stream()
                .filter(p -> p.getType() != PassengerType.INF)
                .map(p -> toBoardingPass(booking, segment, p))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BoardingPassResponse> boardingPasses(String pnr, String lastName) {
        Booking booking = accessService.resolve(pnr, null, lastName);
        List<BoardingPassResponse> passes = new ArrayList<>();
        for (BookingSegment segment : booking.getSegments()) {
            for (Passenger passenger : booking.getPassengers()) {
                if (passenger.getType() == PassengerType.INF) {
                    continue;
                }
                passenger.couponFor(segment)
                        .filter(c -> c.getStatus() == CouponStatus.CHECKED_IN || c.getStatus() == CouponStatus.BOARDED)
                        .ifPresent(c -> passes.add(toBoardingPass(booking, segment, passenger)));
            }
        }
        return passes;
    }

    private CheckInSegment toSegment(Booking booking, BookingSegment segment, Instant now) {
        Flight flight = segment.getFlight();
        boolean open = policy.isOpen(flight, now);
        List<CheckInPassenger> passengers = booking.getPassengers().stream()
                .filter(p -> p.getType() != PassengerType.INF)
                .map(p -> {
                    TicketCoupon coupon = p.couponFor(segment).orElseThrow();
                    String infant = infantOf(booking, p).map(i -> i.getFirstName() + " " + i.getLastName()).orElse(null);
                    boolean checkedIn = coupon.getStatus() == CouponStatus.CHECKED_IN || coupon.getStatus() == CouponStatus.BOARDED;
                    return new CheckInPassenger(p.getId(), p.getTitle() + " " + p.getFirstName() + " " + p.getLastName(),
                            p.getType(), coupon.getSeatNumber(), coupon.getStatus(), checkedIn, infant);
                })
                .toList();
        return new CheckInSegment(segment.getId(), flightMapper.toSummary(flight), segment.getFareFamily().getDisplayName(),
                policy.opensAt(flight), policy.closesAt(flight), open, open ? null : windowMessage(flight, now), passengers);
    }

    private BoardingPassResponse toBoardingPass(Booking booking, BookingSegment segment, Passenger passenger) {
        TicketCoupon coupon = passenger.couponFor(segment).orElseThrow();
        Flight flight = segment.getFlight();
        ZoneId zone = flight.getOrigin().zoneId();
        Duration boardingLead = flight.getAircraftType().isWideBody() ? Duration.ofMinutes(60) : Duration.ofMinutes(45);
        Instant departure = flight.getEffectiveDeparture();

        List<String> services = new ArrayList<>();
        if (passenger.getMealPreference().getSsrCode() != null) {
            services.add(passenger.getMealPreference().getSsrCode());
        }
        if (passenger.getSpecialAssistance() != SpecialAssistance.NONE) {
            services.add(passenger.getSpecialAssistance().name());
        }
        Optional<Passenger> infant = infantOf(booking, passenger);
        infant.ifPresent(i -> services.add("INFT"));

        return new BoardingPassResponse(
                booking.getPnr(),
                passenger.getReservationName(),
                passenger.getTicketNumber(),
                passenger.getFrequentFlyerNumber(),
                flightMapper.toSummary(flight),
                segment.getFareFamily().getCabin(),
                segment.getFareFamily().getDisplayName(),
                coupon.getSeatNumber(),
                coupon.getBoardingGroup() == null ? 3 : coupon.getBoardingGroup(),
                coupon.getBoardingSequence(),
                LocalDateTime.ofInstant(departure.minus(boardingLead), zone),
                LocalDateTime.ofInstant(departure.minus(Duration.ofMinutes(15)), zone),
                segment.getFareFamily().isPriorityServices(),
                segment.getFareFamily().isLoungeAccess(),
                infant.map(i -> i.getFirstName() + " " + i.getLastName()).orElse(null),
                String.join(" ", services),
                barcodeEncoder.encode(passenger, segment, coupon));
    }

    /** Group 1: business and priority fares; then economy boards back-to-front in groups 2 and 3. */
    private int boardingGroupFor(BookingSegment segment, TicketCoupon coupon, Passenger passenger) {
        if (segment.getFareFamily().isPriorityServices() || passenger.getSpecialAssistance() != SpecialAssistance.NONE) {
            return 1;
        }
        if (coupon.getSeatNumber() == null) {
            return 3;
        }
        CabinLayout layout = segment.getFlight().getAircraftType().layoutFor(CabinClass.ECONOMY);
        int row = Integer.parseInt(coupon.getSeatNumber().replaceAll("[^0-9]", ""));
        int midpoint = (layout.firstRow() + layout.lastRow()) / 2;
        return row > midpoint ? 2 : 3;
    }

    private Optional<Passenger> infantOf(Booking booking, Passenger adult) {
        return booking.getPassengers().stream()
                .filter(p -> p.getAccompanyingAdult() != null && p.getAccompanyingAdult().getId().equals(adult.getId()))
                .findFirst();
    }

    private String windowMessage(Flight flight, Instant now) {
        ZoneId zone = flight.getOrigin().zoneId();
        if (now.isBefore(policy.opensAt(flight))) {
            return "Online check-in opens " + WINDOW_FORMAT.format(policy.opensAt(flight).atZone(zone))
                    + " (local time), 48 hours before departure.";
        }
        return "Online check-in for this flight has closed. Please proceed to the airport check-in counter.";
    }

    private void requireTicketed(Booking booking) {
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessRuleException("NOT_TICKETED", switch (booking.getStatus()) {
                case HELD -> "This booking has not been paid for yet. Complete payment to check in.";
                case CANCELLED -> "This booking has been cancelled.";
                case EXPIRED -> "This booking has expired.";
                default -> "This booking is not eligible for check-in.";
            });
        }
    }

    private BookingSegment findSegment(Booking booking, Long segmentId) {
        return booking.getSegments().stream()
                .filter(s -> s.getId().equals(segmentId))
                .findFirst()
                .orElseThrow(() -> ResourceNotFoundException.of("Segment", segmentId));
    }
}
