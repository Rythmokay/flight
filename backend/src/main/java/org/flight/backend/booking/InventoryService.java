package org.flight.backend.booking;

import org.flight.backend.booking.model.Booking;
import org.flight.backend.booking.model.BookingSegment;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class InventoryService {

    /** Returns the booking's seats to the fare buckets of flights that have not yet departed. */
    public void release(Booking booking) {
        int seated = (int) booking.getPassengers().stream().filter(p -> p.getType().occupiesSeat()).count();
        Instant now = Instant.now();
        for (BookingSegment segment : booking.getSegments()) {
            if (segment.getFlight().getScheduledDeparture().isAfter(now)) {
                segment.getFare().release(seated);
            }
        }
    }
}
