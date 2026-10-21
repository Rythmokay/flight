package org.flight.backend.seat;

import org.flight.backend.booking.TicketCouponRepository;
import org.flight.backend.booking.model.TicketCoupon;
import org.flight.backend.flight.model.CabinClass;
import org.flight.backend.flight.model.FareFamily;
import org.flight.backend.flight.model.Flight;
import org.flight.backend.flight.model.FlightFare;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Works out which seats in a cabin are already taken.
 * <p>
 * Seats held by reservations in this system are known exactly. The remainder of the cabin's sold
 * inventory (seats sold through other channels before this system's records begin) is spread across
 * the cabin deterministically, so a seat map always looks the same for the same flight.
 */
@Service
public class SeatOccupancyService {

    private final TicketCouponRepository couponRepository;
    private final SeatCatalog seatCatalog;

    public SeatOccupancyService(TicketCouponRepository couponRepository, SeatCatalog seatCatalog) {
        this.couponRepository = couponRepository;
        this.seatCatalog = seatCatalog;
    }

    /** Seat number to the coupon holding it, for seats assigned through this system. */
    public Map<String, TicketCoupon> assignedSeats(Flight flight) {
        return couponRepository.findActiveSeatAssignments(flight.getId()).stream()
                .collect(Collectors.toMap(TicketCoupon::getSeatNumber, c -> c, (a, b) -> a));
    }

    public Set<String> occupiedSeats(Flight flight, CabinClass cabin) {
        List<SeatDefinition> seats = seatCatalog.seatsFor(flight.getAircraftType(), cabin);
        Map<String, TicketCoupon> assigned = assignedSeats(flight);

        Set<String> occupied = new HashSet<>();
        seats.stream().map(SeatDefinition::seatNumber).filter(assigned::containsKey).forEach(occupied::add);

        List<FareFamily> families = Arrays.stream(FareFamily.values()).filter(f -> f.getCabin() == cabin).toList();
        int available = flight.getFares().stream()
                .filter(fare -> fare.getFareFamily().getCabin() == cabin)
                .mapToInt(FlightFare::getSeatsAvailable)
                .sum();
        long ownPassengers = couponRepository.countSeatedPassengers(flight.getId(), families);
        long soldElsewhere = Math.max(0, seats.size() - available - ownPassengers);

        // Shuffle the full seat list first so the order is stable regardless of our own assignments.
        List<String> order = seats.stream()
                .map(SeatDefinition::seatNumber)
                .collect(Collectors.toCollection(ArrayList::new));
        Collections.shuffle(order, new Random(flight.getId() * 31 + cabin.ordinal()));
        order.stream()
                .filter(seat -> !occupied.contains(seat))
                .limit(soldElsewhere)
                .forEach(occupied::add);
        return occupied;
    }
}
