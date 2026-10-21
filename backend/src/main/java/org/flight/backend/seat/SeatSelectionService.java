package org.flight.backend.seat;

import org.flight.backend.booking.BookingRules;
import org.flight.backend.booking.dto.SeatAssignmentRequest;
import org.flight.backend.booking.model.*;
import org.flight.backend.common.exception.BusinessRuleException;
import org.flight.backend.common.exception.ResourceNotFoundException;
import org.flight.backend.common.model.PassengerType;
import org.flight.backend.flight.model.CabinClass;
import org.flight.backend.flight.model.Flight;
import org.flight.backend.seat.dto.SeatMapResponse;
import org.flight.backend.seat.dto.SeatResponse;
import org.flight.backend.seat.dto.SeatRowResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SeatSelectionService {

    private final SeatCatalog seatCatalog;
    private final SeatOccupancyService occupancyService;
    private final SeatPricingPolicy pricingPolicy;
    private final BookingRules bookingRules;

    public SeatSelectionService(SeatCatalog seatCatalog, SeatOccupancyService occupancyService,
                                SeatPricingPolicy pricingPolicy, BookingRules bookingRules) {
        this.seatCatalog = seatCatalog;
        this.occupancyService = occupancyService;
        this.pricingPolicy = pricingPolicy;
        this.bookingRules = bookingRules;
    }

    public SeatMapResponse seatMap(Booking booking, Long segmentId) {
        BookingSegment segment = findSegment(booking, segmentId);
        Flight flight = segment.getFlight();
        CabinClass cabin = segment.getFareFamily().getCabin();

        Map<String, Long> ownSeats = ownSeatsOn(booking, segment);
        Set<String> occupied = occupancyService.occupiedSeats(flight, cabin);

        List<SeatDefinition> seats = seatCatalog.seatsFor(flight.getAircraftType(), cabin);
        Map<Integer, List<SeatResponse>> byRow = new TreeMap<>();
        for (SeatDefinition seat : seats) {
            Long holder = ownSeats.get(seat.seatNumber());
            boolean available = holder != null || !occupied.contains(seat.seatNumber());
            byRow.computeIfAbsent(seat.row(), r -> new ArrayList<>()).add(new SeatResponse(
                    seat.seatNumber(), String.valueOf(seat.letter()), seat.type(), seat.position(), seat.exitRow(),
                    available, pricingPolicy.priceFor(seat.type(), segment.getFareFamily()), holder));
        }

        List<SeatRowResponse> rows = byRow.entrySet().stream()
                .map(e -> new SeatRowResponse(e.getKey(), e.getValue().getFirst().exitRow(), e.getValue()))
                .toList();

        return new SeatMapResponse(segment.getId(), flight.getDisplayFlightNumber(),
                flight.getOrigin().getIataCode() + " - " + flight.getDestination().getIataCode(),
                flight.getAircraftType().getDisplayName(), cabin, segment.getFareFamily(),
                columnsFor(flight, cabin), rows);
    }

    public void assign(Booking booking, SeatAssignmentRequest request) {
        Instant now = Instant.now();
        if (!bookingRules.canSelectSeats(booking, now)) {
            throw new BusinessRuleException("SEAT_SELECTION_CLOSED", "Seat selection is not available for this booking");
        }
        boolean ticketed = booking.getStatus() == BookingStatus.CONFIRMED;

        Map<Long, Set<String>> requestedPerSegment = new HashMap<>();
        Map<Long, Set<String>> occupiedCache = new HashMap<>();

        for (SeatAssignmentRequest.Assignment assignment : request.assignments()) {
            Passenger passenger = booking.getPassengers().stream()
                    .filter(p -> p.getId().equals(assignment.passengerId()))
                    .findFirst()
                    .orElseThrow(() -> ResourceNotFoundException.of("Passenger", assignment.passengerId()));
            BookingSegment segment = findSegment(booking, assignment.segmentId());
            TicketCoupon coupon = passenger.couponFor(segment)
                    .orElseThrow(() -> ResourceNotFoundException.of("Coupon for segment", segment.getId()));

            if (passenger.getType() == PassengerType.INF) {
                throw new BusinessRuleException("INFANT_NO_SEAT", "Infants travel on an adult's lap and do not need a seat");
            }
            if (!bookingRules.isSeatChangeOpen(booking, segment, now)) {
                throw new BusinessRuleException("SEAT_SELECTION_CLOSED",
                        "Seats can no longer be changed for " + segment.getFlight().getDisplayFlightNumber());
            }

            if (assignment.seatNumber() == null) {
                if (ticketed && coupon.getSeatCharge().signum() > 0) {
                    throw new BusinessRuleException("PAID_SEAT", "A purchased seat cannot be released");
                }
                clearSeat(coupon);
                continue;
            }

            String seatNumber = assignment.seatNumber().toUpperCase(Locale.ROOT);
            CabinClass cabin = segment.getFareFamily().getCabin();
            SeatDefinition seat = seatCatalog.find(segment.getFlight().getAircraftType(), cabin, seatNumber)
                    .orElseThrow(() -> new BusinessRuleException("INVALID_SEAT",
                            "Seat " + seatNumber + " is not available in " + cabin.getDisplayName()));

            if (!requestedPerSegment.computeIfAbsent(segment.getId(), k -> new HashSet<>()).add(seatNumber)) {
                throw new BusinessRuleException("SEAT_TAKEN", "Seat " + seatNumber + " was selected for more than one passenger");
            }

            Set<String> occupied = occupiedCache.computeIfAbsent(segment.getId(), id -> {
                Set<String> taken = new HashSet<>(occupancyService.occupiedSeats(segment.getFlight(), cabin));
                taken.removeAll(ownSeatsOn(booking, segment).keySet());
                return taken;
            });
            if (occupied.contains(seatNumber)) {
                throw new BusinessRuleException("SEAT_TAKEN", "Seat " + seatNumber + " has just been taken. Please choose another seat.",
                        HttpStatus.CONFLICT);
            }

            checkEligibility(booking, passenger, seat);

            BigDecimal price = pricingPolicy.priceFor(seat.type(), segment.getFareFamily());
            if (ticketed && price.compareTo(coupon.getSeatCharge()) > 0) {
                throw new BusinessRuleException("PAID_SEAT_AFTER_TICKETING",
                        "Chargeable seats can only be purchased before payment. Please choose an included seat.");
            }

            coupon.setSeatNumber(seat.seatNumber());
            coupon.setSeatType(seat.type());
            if (!ticketed) {
                coupon.setSeatCharge(price);
            }
        }

        ensureNoDuplicateSeats(booking);
        booking.recalculateSeatCharges();
    }

    private void ensureNoDuplicateSeats(Booking booking) {
        for (BookingSegment segment : booking.getSegments()) {
            Set<String> seen = new HashSet<>();
            for (Passenger passenger : booking.getPassengers()) {
                passenger.couponFor(segment)
                        .map(TicketCoupon::getSeatNumber)
                        .filter(Objects::nonNull)
                        .filter(seat -> !seen.add(seat))
                        .ifPresent(seat -> {
                            throw new BusinessRuleException("SEAT_TAKEN",
                                    "Seat " + seat + " is assigned to two passengers in this booking");
                        });
            }
        }
    }

    /**
     * Assigns free-of-charge seats to passengers that do not have one yet (used at check-in),
     * keeping the party together where possible.
     */
    public void autoAssign(Booking booking, BookingSegment segment, List<Passenger> passengers) {
        List<TicketCoupon> unseated = passengers.stream()
                .filter(p -> p.getType().occupiesSeat())
                .map(p -> p.couponFor(segment).orElseThrow())
                .filter(c -> c.getSeatNumber() == null)
                .toList();
        if (unseated.isEmpty()) {
            return;
        }

        Flight flight = segment.getFlight();
        CabinClass cabin = segment.getFareFamily().getCabin();
        Set<String> occupied = occupancyService.occupiedSeats(flight, cabin);
        List<SeatDefinition> free = seatCatalog.seatsFor(flight.getAircraftType(), cabin).stream()
                .filter(s -> !occupied.contains(s.seatNumber()))
                .filter(s -> !s.exitRow())
                .filter(s -> s.type() == SeatType.STANDARD || s.type() == SeatType.BUSINESS)
                .toList();

        List<SeatDefinition> chosen = findBlockInRow(free, unseated.size());
        if (chosen.size() < unseated.size()) {
            chosen = free.stream().limit(unseated.size()).toList();
        }
        if (chosen.size() < unseated.size()) {
            throw new BusinessRuleException("NO_SEATS", "We could not assign seats automatically. Please contact us.",
                    HttpStatus.CONFLICT);
        }
        for (int i = 0; i < unseated.size(); i++) {
            unseated.get(i).setSeatNumber(chosen.get(i).seatNumber());
            unseated.get(i).setSeatType(chosen.get(i).type());
        }
    }

    private List<SeatDefinition> findBlockInRow(List<SeatDefinition> free, int size) {
        Map<Integer, List<SeatDefinition>> byRow = free.stream()
                .collect(Collectors.groupingBy(SeatDefinition::row, TreeMap::new, Collectors.toList()));
        return byRow.values().stream()
                .filter(seats -> seats.size() >= size)
                .findFirst()
                .map(seats -> seats.subList(0, size))
                .orElse(List.of());
    }

    private void checkEligibility(Booking booking, Passenger passenger, SeatDefinition seat) {
        if (!seat.exitRow()) {
            return;
        }
        boolean carriesInfant = booking.getPassengers().stream()
                .anyMatch(p -> p.getAccompanyingAdult() != null && p.getAccompanyingAdult().getId().equals(passenger.getId()));
        if (passenger.getType() != PassengerType.ADT || carriesInfant
                || passenger.getSpecialAssistance() != SpecialAssistance.NONE) {
            throw new BusinessRuleException("EXIT_ROW_RESTRICTED", "Exit row seats are restricted to adults travelling "
                    + "without an infant who are able and willing to assist in an emergency");
        }
    }

    private void clearSeat(TicketCoupon coupon) {
        coupon.setSeatNumber(null);
        coupon.setSeatType(null);
        coupon.setSeatCharge(BigDecimal.ZERO);
    }

    private Map<String, Long> ownSeatsOn(Booking booking, BookingSegment segment) {
        Map<String, Long> seats = new HashMap<>();
        for (Passenger passenger : booking.getPassengers()) {
            passenger.couponFor(segment)
                    .filter(c -> c.getSeatNumber() != null)
                    .ifPresent(c -> seats.put(c.getSeatNumber(), passenger.getId()));
        }
        return seats;
    }

    private BookingSegment findSegment(Booking booking, Long segmentId) {
        return booking.getSegments().stream()
                .filter(s -> s.getId().equals(segmentId))
                .findFirst()
                .orElseThrow(() -> ResourceNotFoundException.of("Segment", segmentId));
    }

    private List<String> columnsFor(Flight flight, CabinClass cabin) {
        List<String> columns = new ArrayList<>();
        List<List<Character>> groups = flight.getAircraftType().layoutFor(cabin).seatGroups();
        for (int i = 0; i < groups.size(); i++) {
            if (i > 0) {
                columns.add("");
            }
            groups.get(i).forEach(letter -> columns.add(String.valueOf(letter)));
        }
        return columns;
    }
}
