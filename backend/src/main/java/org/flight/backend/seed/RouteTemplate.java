package org.flight.backend.seed;

import org.flight.backend.flight.model.AircraftType;

import java.time.LocalTime;

/**
 * A scheduled service operated daily, e.g. AX101 DEL-BOM departing 06:00.
 */
record RouteTemplate(int flightNumber, String origin, String destination, LocalTime departure,
                     AircraftType aircraft, String departureTerminal, String arrivalTerminal) {
}
