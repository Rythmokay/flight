package org.flight.backend.flight;

import org.flight.backend.flight.model.Flight;
import org.flight.backend.flight.model.FlightStatus;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Derives the live operational status of a flight from its schedule and the stored
 * status set by flight operations (delays and cancellations).
 */
@Component
public class FlightStatusResolver {

    static final Duration BOARDING_STARTS = Duration.ofMinutes(45);
    static final Duration GATE_CLOSES = Duration.ofMinutes(15);

    public FlightStatus resolve(Flight flight) {
        return resolve(flight, Instant.now());
    }

    public FlightStatus resolve(Flight flight, Instant now) {
        if (flight.getStatus() == FlightStatus.CANCELLED) {
            return FlightStatus.CANCELLED;
        }
        Instant departure = flight.getEffectiveDeparture();
        Duration delay = Duration.between(flight.getScheduledDeparture(), departure);
        Instant arrival = flight.getScheduledArrival().plus(delay.isNegative() ? Duration.ZERO : delay);

        if (!now.isBefore(arrival)) {
            return FlightStatus.LANDED;
        }
        if (!now.isBefore(departure)) {
            return FlightStatus.DEPARTED;
        }
        if (!now.isBefore(departure.minus(GATE_CLOSES))) {
            return FlightStatus.GATE_CLOSED;
        }
        if (!now.isBefore(departure.minus(BOARDING_STARTS))) {
            return FlightStatus.BOARDING;
        }
        return delay.toMinutes() >= 15 ? FlightStatus.DELAYED : FlightStatus.SCHEDULED;
    }
}
