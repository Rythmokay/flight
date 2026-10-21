package org.flight.backend.service;

import org.flight.backend.model.Flight;
import org.flight.backend.model.FlightFare;
import org.flight.backend.model.SeatDefinition;
import org.flight.backend.model.TicketCoupon;
import org.flight.backend.model.enums.CabinClass;
import org.flight.backend.model.enums.FareFamily;
import org.flight.backend.repository.TicketCouponRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Works out which seats on a flight are already taken.
 * <p>
 * Seats chosen through this app are stored in the database, so we know them exactly.
 * The demo schedule also pretends some seats were sold elsewhere (to make flights look realistic).
 * Those seats are picked "randomly", but with a fixed random seed per flight, so the same flight
 * always shows the same taken seats.
 */
@Service
public class SeatOccupancyService {

    private final TicketCouponRepository ticketCouponRepository;
    private final SeatCatalog seatCatalog;

    public SeatOccupancyService(TicketCouponRepository ticketCouponRepository, SeatCatalog seatCatalog) {
        this.ticketCouponRepository = ticketCouponRepository;
        this.seatCatalog = seatCatalog;
    }

    /** Seat numbers that are not free in one cabin of a flight. */
    public Set<String> findOccupiedSeats(Flight flight, CabinClass cabin) {
        List<SeatDefinition> allSeats = seatCatalog.getSeats(flight.getAircraftType(), cabin);

        // 1. Seats chosen by passengers in this app.
        Set<String> occupiedSeats = new HashSet<>();
        for (TicketCoupon coupon : ticketCouponRepository.findActiveSeatAssignments(flight.getId())) {
            occupiedSeats.add(coupon.getSeatNumber());
        }

        // 2. Seats sold elsewhere = cabin size - seats still for sale - passengers booked in this app.
        int seatsStillForSale = countSeatsForSale(flight, cabin);
        long passengersBookedInApp = ticketCouponRepository.countSeatedPassengers(flight.getId(), fareFamiliesIn(cabin));
        long seatsSoldElsewhere = Math.max(0, allSeats.size() - seatsStillForSale - passengersBookedInApp);

        // Shuffle all seats with a fixed seed so the result never changes for this flight,
        // then mark the first free ones as sold elsewhere.
        List<String> shuffledSeatNumbers = new ArrayList<>();
        for (SeatDefinition seat : allSeats) {
            shuffledSeatNumbers.add(seat.seatNumber());
        }
        long fixedSeed = flight.getId() * 31 + cabin.ordinal();
        Collections.shuffle(shuffledSeatNumbers, new Random(fixedSeed));

        long seatsMarked = 0;
        for (String seatNumber : shuffledSeatNumbers) {
            if (seatsMarked >= seatsSoldElsewhere) {
                break;
            }
            if (!occupiedSeats.contains(seatNumber)) {
                occupiedSeats.add(seatNumber);
                seatsMarked++;
            }
        }
        return occupiedSeats;
    }

    private int countSeatsForSale(Flight flight, CabinClass cabin) {
        int seatsForSale = 0;
        for (FlightFare fare : flight.getFares()) {
            if (fare.getFareFamily().getCabin() == cabin) {
                seatsForSale += fare.getSeatsAvailable();
            }
        }
        return seatsForSale;
    }

    private List<FareFamily> fareFamiliesIn(CabinClass cabin) {
        List<FareFamily> fareFamilies = new ArrayList<>();
        for (FareFamily fareFamily : FareFamily.values()) {
            if (fareFamily.getCabin() == cabin) {
                fareFamilies.add(fareFamily);
            }
        }
        return fareFamilies;
    }
}
