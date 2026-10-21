package org.flight.backend.service;

import org.flight.backend.model.Booking;
import org.flight.backend.model.BookingSegment;
import org.flight.backend.model.Passenger;

import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class InventoryService {

    /** Returns the booking's seats to the fare buckets of flights that have not yet departed. */
    public void release(Booking booking) {
        // Infants don't hold a seat, so only count the other passengers.
        int seated = 0;
        for (Passenger passenger : booking.getPassengers()) {
            if (passenger.getType().occupiesSeat()) {
                seated++;
            }
        }
        Instant now = Instant.now();
        for (BookingSegment segment : booking.getSegments()) {
            if (segment.getFlight().getScheduledDeparture().isAfter(now)) {
                segment.getFare().release(seated);
            }
        }
    }
}
