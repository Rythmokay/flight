package org.flight.backend.service;

import org.flight.backend.config.AppProperties;
import org.flight.backend.dto.response.FlightSummary;
import org.flight.backend.model.Flight;

import org.springframework.stereotype.Component;

@Component
public class FlightMapper {

    private final FlightStatusResolver statusResolver;
    private final String carrierName;

    public FlightMapper(FlightStatusResolver statusResolver, AppProperties properties) {
        this.statusResolver = statusResolver;
        this.carrierName = properties.airline().name();
    }

    public FlightSummary toSummary(Flight flight) {
        return FlightSummary.from(flight, carrierName, statusResolver.resolve(flight));
    }
}
