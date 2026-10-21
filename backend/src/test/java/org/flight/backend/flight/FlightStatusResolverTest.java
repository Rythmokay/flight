package org.flight.backend.flight;

import org.flight.backend.airport.Airport;
import org.flight.backend.flight.model.Flight;
import org.flight.backend.flight.model.FlightStatus;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class FlightStatusResolverTest {

    private final FlightStatusResolver resolver = new FlightStatusResolver();
    private final Instant departure = Instant.parse("2026-11-01T06:00:00Z");

    @Test
    void derivesStatusFromSchedule() {
        Flight flight = flight();
        assertThat(resolver.resolve(flight, departure.minus(Duration.ofHours(3)))).isEqualTo(FlightStatus.SCHEDULED);
        assertThat(resolver.resolve(flight, departure.minus(Duration.ofMinutes(30)))).isEqualTo(FlightStatus.BOARDING);
        assertThat(resolver.resolve(flight, departure.minus(Duration.ofMinutes(10)))).isEqualTo(FlightStatus.GATE_CLOSED);
        assertThat(resolver.resolve(flight, departure.plus(Duration.ofMinutes(30)))).isEqualTo(FlightStatus.DEPARTED);
        assertThat(resolver.resolve(flight, departure.plus(Duration.ofHours(3)))).isEqualTo(FlightStatus.LANDED);
    }

    @Test
    void reportsDelayAndShiftsBoardingWindow() {
        Flight flight = flight();
        flight.setEstimatedDeparture(departure.plus(Duration.ofMinutes(90)));
        assertThat(resolver.resolve(flight, departure.minus(Duration.ofHours(1)))).isEqualTo(FlightStatus.DELAYED);
        assertThat(resolver.resolve(flight, departure.plus(Duration.ofMinutes(60)))).isEqualTo(FlightStatus.BOARDING);
    }

    @Test
    void cancellationOverridesSchedule() {
        Flight flight = flight();
        flight.setStatus(FlightStatus.CANCELLED);
        assertThat(resolver.resolve(flight, departure.plus(Duration.ofHours(5)))).isEqualTo(FlightStatus.CANCELLED);
    }

    private Flight flight() {
        Airport del = new Airport("DEL", "VIDP", "Delhi", "New Delhi", "India", "IN", "Asia/Kolkata", 28.5, 77.1);
        Airport bom = new Airport("BOM", "VABB", "Mumbai", "Mumbai", "India", "IN", "Asia/Kolkata", 19.0, 72.8);
        Flight flight = new Flight();
        flight.setOrigin(del);
        flight.setDestination(bom);
        flight.setScheduledDeparture(departure);
        flight.setScheduledArrival(departure.plus(Duration.ofMinutes(125)));
        return flight;
    }
}
