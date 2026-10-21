package org.flight.backend.flight.dto;

import org.flight.backend.airport.dto.AirportResponse;
import org.flight.backend.flight.model.Flight;
import org.flight.backend.flight.model.FlightStatus;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Operational details of a dated flight, shared by search results, itineraries and boarding passes.
 */
public record FlightSummary(
        Long flightId,
        String flightNumber,
        String operatingCarrier,
        AirportResponse origin,
        AirportResponse destination,
        LocalDateTime departureLocal,
        LocalDateTime arrivalLocal,
        Instant departureUtc,
        Instant arrivalUtc,
        LocalDateTime estimatedDepartureLocal,
        int durationMinutes,
        int arrivalDayOffset,
        String departureTerminal,
        String arrivalTerminal,
        String departureGate,
        String aircraft,
        String aircraftCode,
        int distanceMiles,
        boolean international,
        FlightStatus status
) {

    public static FlightSummary from(Flight flight, String carrierName, FlightStatus status) {
        LocalDateTime departure = flight.getDepartureLocal();
        LocalDateTime arrival = flight.getArrivalLocal();
        LocalDateTime estimated = flight.getEstimatedDeparture() == null ? null
                : LocalDateTime.ofInstant(flight.getEstimatedDeparture(), flight.getOrigin().zoneId());
        return new FlightSummary(
                flight.getId(),
                flight.getDisplayFlightNumber(),
                carrierName,
                AirportResponse.from(flight.getOrigin()),
                AirportResponse.from(flight.getDestination()),
                departure,
                arrival,
                flight.getScheduledDeparture(),
                flight.getScheduledArrival(),
                estimated,
                flight.getDurationMinutes(),
                (int) ChronoUnit.DAYS.between(departure.toLocalDate(), arrival.toLocalDate()),
                flight.getDepartureTerminal(),
                flight.getArrivalTerminal(),
                flight.getDepartureGate(),
                flight.getAircraftType().getDisplayName(),
                flight.getAircraftType().getIataCode(),
                flight.getDistanceMiles(),
                flight.isInternational(),
                status);
    }
}
