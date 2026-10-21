package org.flight.backend.service;

import org.flight.backend.dto.request.SeatAssignmentRequest;
import org.flight.backend.dto.response.SeatMapResponse;
import org.flight.backend.dto.response.SeatResponse;
import org.flight.backend.dto.response.SeatRowResponse;
import org.flight.backend.exception.BusinessRuleException;
import org.flight.backend.exception.ResourceNotFoundException;
import org.flight.backend.model.Booking;
import org.flight.backend.model.BookingSegment;
import org.flight.backend.model.Flight;
import org.flight.backend.model.Passenger;
import org.flight.backend.model.SeatDefinition;
import org.flight.backend.model.TicketCoupon;
import org.flight.backend.model.enums.BookingStatus;
import org.flight.backend.model.enums.CabinClass;
import org.flight.backend.model.enums.PassengerType;
import org.flight.backend.model.enums.SeatType;
import org.flight.backend.model.enums.SpecialAssistance;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Seat maps and seat choices for a booking.
 */
@Service
public class SeatSelectionService {

    private final SeatCatalog seatCatalog;
    private final SeatOccupancyService seatOccupancyService;
    private final SeatPricingPolicy seatPricingPolicy;
    private final BookingRules bookingRules;

    public SeatSelectionService(SeatCatalog seatCatalog, SeatOccupancyService seatOccupancyService,
                                SeatPricingPolicy seatPricingPolicy, BookingRules bookingRules) {
        this.seatCatalog = seatCatalog;
        this.seatOccupancyService = seatOccupancyService;
        this.seatPricingPolicy = seatPricingPolicy;
        this.bookingRules = bookingRules;
    }

    // ------------------------------------------------------------------
    // Seat map
    // ------------------------------------------------------------------

    /** Builds the seat map for one flight of the booking, showing which seats are free and what they cost. */
    public SeatMapResponse getSeatMap(Booking booking, Long segmentId) {
        BookingSegment segment = findSegment(booking, segmentId);
        Flight flight = segment.getFlight();
        CabinClass cabin = segment.getFareFamily().getCabin();

        Map<String, Long> seatsHeldByThisBooking = findSeatsHeldByBooking(booking, segment);
        Set<String> occupiedSeats = seatOccupancyService.findOccupiedSeats(flight, cabin);

        // Group the seats by row number. A TreeMap keeps the rows in ascending order.
        Map<Integer, List<SeatResponse>> seatsByRow = new TreeMap<>();
        for (SeatDefinition seat : seatCatalog.getSeats(flight.getAircraftType(), cabin)) {
            Long passengerHoldingSeat = seatsHeldByThisBooking.get(seat.seatNumber());
            // A seat this booking already holds is still "available" to this booking.
            boolean available = passengerHoldingSeat != null || !occupiedSeats.contains(seat.seatNumber());
            BigDecimal price = seatPricingPolicy.getPrice(seat.type(), segment.getFareFamily());

            SeatResponse seatResponse = new SeatResponse(seat.seatNumber(), String.valueOf(seat.letter()), seat.type(),
                    seat.position(), seat.exitRow(), available, price, passengerHoldingSeat);

            seatsByRow.putIfAbsent(seat.row(), new ArrayList<>());
            seatsByRow.get(seat.row()).add(seatResponse);
        }

        List<SeatRowResponse> rows = new ArrayList<>();
        for (Map.Entry<Integer, List<SeatResponse>> row : seatsByRow.entrySet()) {
            boolean exitRow = row.getValue().getFirst().exitRow();
            rows.add(new SeatRowResponse(row.getKey(), exitRow, row.getValue()));
        }

        String route = flight.getOrigin().getIataCode() + " - " + flight.getDestination().getIataCode();
        return new SeatMapResponse(segment.getId(), flight.getDisplayFlightNumber(), route,
                flight.getAircraftType().getDisplayName(), cabin, segment.getFareFamily(),
                getColumnLetters(flight, cabin), rows);
    }

    // ------------------------------------------------------------------
    // Choosing seats
    // ------------------------------------------------------------------

    /** Saves the seats the customer picked. Every choice is checked before anything is saved. */
    public void assignSeats(Booking booking, SeatAssignmentRequest request) {
        Instant now = Instant.now();
        if (!bookingRules.canSelectSeats(booking, now)) {
            throw new BusinessRuleException("SEAT_SELECTION_CLOSED", "Seat selection is not available for this booking");
        }
        // After payment, customers may only move to seats their fare already covers.
        boolean alreadyPaid = booking.getStatus() == BookingStatus.CONFIRMED;

        // Seats picked in this request, per flight, to catch the same seat being picked twice.
        Map<Long, Set<String>> seatsPickedPerFlight = new HashMap<>();

        for (SeatAssignmentRequest.Assignment assignment : request.assignments()) {
            Passenger passenger = findPassenger(booking, assignment.passengerId());
            BookingSegment segment = findSegment(booking, assignment.segmentId());
            TicketCoupon coupon = findCoupon(passenger, segment);

            if (passenger.getType() == PassengerType.INF) {
                throw new BusinessRuleException("INFANT_NO_SEAT", "Infants travel on an adult's lap and do not need a seat");
            }
            if (!bookingRules.isSeatChangeOpen(booking, segment, now)) {
                throw new BusinessRuleException("SEAT_SELECTION_CLOSED",
                        "Seats can no longer be changed for " + segment.getFlight().getDisplayFlightNumber());
            }

            // A missing seat number means "remove my seat".
            if (assignment.seatNumber() == null) {
                removeSeat(coupon, alreadyPaid);
                continue;
            }

            String seatNumber = assignment.seatNumber().toUpperCase(Locale.ROOT);
            SeatDefinition seat = findSeatOnAircraft(segment, seatNumber);

            Set<String> seatsPickedOnThisFlight = seatsPickedPerFlight.computeIfAbsent(segment.getId(), id -> new HashSet<>());
            if (seatsPickedOnThisFlight.contains(seatNumber)) {
                throw new BusinessRuleException("SEAT_TAKEN", "Seat " + seatNumber + " was selected for more than one passenger");
            }
            seatsPickedOnThisFlight.add(seatNumber);

            checkSeatIsFree(booking, segment, seatNumber);
            checkExitRowRules(booking, passenger, seat);

            BigDecimal seatPrice = seatPricingPolicy.getPrice(seat.type(), segment.getFareFamily());
            if (alreadyPaid && seatPrice.compareTo(coupon.getSeatCharge()) > 0) {
                throw new BusinessRuleException("PAID_SEAT_AFTER_TICKETING",
                        "Chargeable seats can only be purchased before payment. Please choose an included seat.");
            }

            coupon.setSeatNumber(seat.seatNumber());
            coupon.setSeatType(seat.type());
            if (!alreadyPaid) {
                coupon.setSeatCharge(seatPrice);
            }
        }

        checkNoSeatIsUsedTwice(booking);
        booking.recalculateSeatCharges();
    }

    /**
     * Gives every passenger without a seat a free standard seat (used at check-in),
     * keeping the group in one row when possible.
     */
    public void assignFreeSeats(BookingSegment segment, List<Passenger> passengers) {
        List<TicketCoupon> couponsWithoutSeat = new ArrayList<>();
        for (Passenger passenger : passengers) {
            if (!passenger.getType().occupiesSeat()) {
                continue; // infants sit on a lap
            }
            TicketCoupon coupon = findCoupon(passenger, segment);
            if (coupon.getSeatNumber() == null) {
                couponsWithoutSeat.add(coupon);
            }
        }
        if (couponsWithoutSeat.isEmpty()) {
            return;
        }

        List<SeatDefinition> freeSeats = findFreeIncludedSeats(segment);
        int seatsNeeded = couponsWithoutSeat.size();

        List<SeatDefinition> chosenSeats = findSeatsTogetherInOneRow(freeSeats, seatsNeeded);
        if (chosenSeats.isEmpty() && freeSeats.size() >= seatsNeeded) {
            // No row has enough seats together; take the first free seats instead.
            chosenSeats = freeSeats.subList(0, seatsNeeded);
        }
        if (chosenSeats.size() < seatsNeeded) {
            throw new BusinessRuleException("NO_SEATS", "We could not assign seats automatically. Please contact us.",
                    HttpStatus.CONFLICT);
        }

        for (int index = 0; index < seatsNeeded; index++) {
            TicketCoupon coupon = couponsWithoutSeat.get(index);
            SeatDefinition seat = chosenSeats.get(index);
            coupon.setSeatNumber(seat.seatNumber());
            coupon.setSeatType(seat.type());
        }
    }

    // ------------------------------------------------------------------
    // Rules
    // ------------------------------------------------------------------

    private void removeSeat(TicketCoupon coupon, boolean alreadyPaid) {
        boolean seatWasPaidFor = coupon.getSeatCharge().compareTo(BigDecimal.ZERO) > 0;
        if (alreadyPaid && seatWasPaidFor) {
            throw new BusinessRuleException("PAID_SEAT", "A purchased seat cannot be released");
        }
        coupon.setSeatNumber(null);
        coupon.setSeatType(null);
        coupon.setSeatCharge(BigDecimal.ZERO);
    }

    private void checkSeatIsFree(Booking booking, BookingSegment segment, String seatNumber) {
        CabinClass cabin = segment.getFareFamily().getCabin();
        Set<String> occupiedSeats = new HashSet<>(seatOccupancyService.findOccupiedSeats(segment.getFlight(), cabin));
        // Seats held by this same booking may be swapped between its passengers.
        occupiedSeats.removeAll(findSeatsHeldByBooking(booking, segment).keySet());

        if (occupiedSeats.contains(seatNumber)) {
            throw new BusinessRuleException("SEAT_TAKEN",
                    "Seat " + seatNumber + " has just been taken. Please choose another seat.", HttpStatus.CONFLICT);
        }
    }

    /** Exit rows are only for adults, travelling without an infant, who need no special assistance. */
    private void checkExitRowRules(Booking booking, Passenger passenger, SeatDefinition seat) {
        if (!seat.exitRow()) {
            return;
        }
        boolean isAdult = passenger.getType() == PassengerType.ADT;
        boolean needsAssistance = passenger.getSpecialAssistance() != SpecialAssistance.NONE;
        if (!isAdult || travelsWithInfant(booking, passenger) || needsAssistance) {
            throw new BusinessRuleException("EXIT_ROW_RESTRICTED", "Exit row seats are restricted to adults travelling "
                    + "without an infant who are able and willing to assist in an emergency");
        }
    }

    /** Final safety check: two passengers in one booking must never share a seat. */
    private void checkNoSeatIsUsedTwice(Booking booking) {
        for (BookingSegment segment : booking.getSegments()) {
            Set<String> seatsSeen = new HashSet<>();
            for (Passenger passenger : booking.getPassengers()) {
                String seatNumber = findCoupon(passenger, segment).getSeatNumber();
                if (seatNumber == null) {
                    continue;
                }
                if (seatsSeen.contains(seatNumber)) {
                    throw new BusinessRuleException("SEAT_TAKEN",
                            "Seat " + seatNumber + " is assigned to two passengers in this booking");
                }
                seatsSeen.add(seatNumber);
            }
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Free standard (or business) seats outside the exit rows: the seats given away at check-in. */
    private List<SeatDefinition> findFreeIncludedSeats(BookingSegment segment) {
        Flight flight = segment.getFlight();
        CabinClass cabin = segment.getFareFamily().getCabin();
        Set<String> occupiedSeats = seatOccupancyService.findOccupiedSeats(flight, cabin);

        List<SeatDefinition> freeSeats = new ArrayList<>();
        for (SeatDefinition seat : seatCatalog.getSeats(flight.getAircraftType(), cabin)) {
            boolean included = seat.type() == SeatType.STANDARD || seat.type() == SeatType.BUSINESS;
            if (included && !seat.exitRow() && !occupiedSeats.contains(seat.seatNumber())) {
                freeSeats.add(seat);
            }
        }
        return freeSeats;
    }

    /** The first row that has enough free seats for the whole group, or an empty list if none does. */
    private List<SeatDefinition> findSeatsTogetherInOneRow(List<SeatDefinition> freeSeats, int seatsNeeded) {
        Map<Integer, List<SeatDefinition>> freeSeatsByRow = new TreeMap<>();
        for (SeatDefinition seat : freeSeats) {
            freeSeatsByRow.putIfAbsent(seat.row(), new ArrayList<>());
            freeSeatsByRow.get(seat.row()).add(seat);
        }
        for (List<SeatDefinition> seatsInRow : freeSeatsByRow.values()) {
            if (seatsInRow.size() >= seatsNeeded) {
                return seatsInRow.subList(0, seatsNeeded);
            }
        }
        return List.of();
    }

    /** Seat number -> passenger id, for the seats this booking already holds on a flight. */
    private Map<String, Long> findSeatsHeldByBooking(Booking booking, BookingSegment segment) {
        Map<String, Long> seats = new HashMap<>();
        for (Passenger passenger : booking.getPassengers()) {
            String seatNumber = findCoupon(passenger, segment).getSeatNumber();
            if (seatNumber != null) {
                seats.put(seatNumber, passenger.getId());
            }
        }
        return seats;
    }

    private boolean travelsWithInfant(Booking booking, Passenger adult) {
        for (Passenger passenger : booking.getPassengers()) {
            Passenger infantsAdult = passenger.getAccompanyingAdult();
            if (infantsAdult != null && infantsAdult.getId().equals(adult.getId())) {
                return true;
            }
        }
        return false;
    }

    private SeatDefinition findSeatOnAircraft(BookingSegment segment, String seatNumber) {
        CabinClass cabin = segment.getFareFamily().getCabin();
        return seatCatalog.findSeat(segment.getFlight().getAircraftType(), cabin, seatNumber)
                .orElseThrow(() -> new BusinessRuleException("INVALID_SEAT",
                        "Seat " + seatNumber + " is not available in " + cabin.getDisplayName()));
    }

    private Passenger findPassenger(Booking booking, Long passengerId) {
        for (Passenger passenger : booking.getPassengers()) {
            if (passenger.getId().equals(passengerId)) {
                return passenger;
            }
        }
        throw ResourceNotFoundException.of("Passenger", passengerId);
    }

    private BookingSegment findSegment(Booking booking, Long segmentId) {
        for (BookingSegment segment : booking.getSegments()) {
            if (segment.getId().equals(segmentId)) {
                return segment;
            }
        }
        throw ResourceNotFoundException.of("Segment", segmentId);
    }

    private TicketCoupon findCoupon(Passenger passenger, BookingSegment segment) {
        return passenger.couponFor(segment)
                .orElseThrow(() -> ResourceNotFoundException.of("Coupon for segment", segment.getId()));
    }

    /** Column headers for the seat map, e.g. ["A", "B", "C", "", "D", "E", "F"] ("" marks the aisle). */
    private List<String> getColumnLetters(Flight flight, CabinClass cabin) {
        List<String> columns = new ArrayList<>();
        List<List<Character>> seatGroups = flight.getAircraftType().layoutFor(cabin).seatGroups();
        for (int groupIndex = 0; groupIndex < seatGroups.size(); groupIndex++) {
            if (groupIndex > 0) {
                columns.add(""); // aisle between seat groups
            }
            for (Character letter : seatGroups.get(groupIndex)) {
                columns.add(String.valueOf(letter));
            }
        }
        return columns;
    }
}
