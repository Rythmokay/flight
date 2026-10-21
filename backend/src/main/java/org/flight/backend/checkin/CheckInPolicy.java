package org.flight.backend.checkin;

import org.flight.backend.config.AppProperties;
import org.flight.backend.flight.model.Flight;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Online check-in window: opens a configured number of hours before departure and
 * closes shortly before the flight.
 */
@Component
public class CheckInPolicy {

    private final Duration opensBefore;
    private final Duration closesBefore;

    public CheckInPolicy(AppProperties properties) {
        this.opensBefore = Duration.ofHours(properties.checkIn().opensHoursBeforeDeparture());
        this.closesBefore = Duration.ofMinutes(properties.checkIn().closesMinutesBeforeDeparture());
    }

    public Instant opensAt(Flight flight) {
        return flight.getScheduledDeparture().minus(opensBefore);
    }

    public Instant closesAt(Flight flight) {
        return flight.getEffectiveDeparture().minus(closesBefore);
    }

    public boolean isOpen(Flight flight, Instant now) {
        return !now.isBefore(opensAt(flight)) && now.isBefore(closesAt(flight));
    }
}
