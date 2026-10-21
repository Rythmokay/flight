package org.flight.backend.service;

import org.flight.backend.dto.response.FlightStatusResponse;
import org.flight.backend.dto.response.FlightSummary;
import org.flight.backend.exception.ResourceNotFoundException;
import org.flight.backend.model.Flight;
import org.flight.backend.model.enums.FlightStatus;
import org.flight.backend.repository.FlightRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class FlightStatusService {

    private final FlightRepository flightRepository;
    private final FlightMapper flightMapper;

    public FlightStatusService(FlightRepository flightRepository, FlightMapper flightMapper) {
        this.flightRepository = flightRepository;
        this.flightMapper = flightMapper;
    }

    public FlightStatusResponse byFlightNumber(String flightNumber, LocalDate date) {
        String normalised = flightNumber.replace(" ", "").toUpperCase(Locale.ROOT);
        Flight flight = flightRepository.findByFlightNumberAndDepartureDate(normalised, date)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "We couldn't find flight " + flightNumber.toUpperCase(Locale.ROOT) + " operating on " + date));
        return toStatus(flight);
    }

    public List<FlightStatusResponse> byRoute(String origin, String destination, LocalDate date) {
        return flightRepository.findByOriginIataCodeAndDestinationIataCodeAndDepartureDateOrderByScheduledDeparture(
                        origin.toUpperCase(Locale.ROOT), destination.toUpperCase(Locale.ROOT), date)
                .stream().map(this::toStatus).toList();
    }

    public FlightStatusResponse toStatus(Flight flight) {
        FlightSummary summary = flightMapper.toSummary(flight);
        int delay = (int) Duration.between(flight.getScheduledDeparture(), flight.getEffectiveDeparture()).toMinutes();
        LocalDateTime estimated = LocalDateTime.ofInstant(flight.getEffectiveDeparture(), flight.getOrigin().zoneId());
        return new FlightStatusResponse(summary, summary.status(), estimated, Math.max(delay, 0), remarksFor(summary.status(), delay));
    }

    private String remarksFor(FlightStatus status, int delayMinutes) {
        return switch (status) {
            case SCHEDULED -> "On time";
            case DELAYED -> "Delayed by " + delayMinutes + " min";
            case BOARDING -> "Boarding at gate";
            case GATE_CLOSED -> "Gate closed";
            case DEPARTED -> "Departed";
            case LANDED -> "Landed";
            case CANCELLED -> "Cancelled. Affected passengers will be contacted.";
        };
    }
}
