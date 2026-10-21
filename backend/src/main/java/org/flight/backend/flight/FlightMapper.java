package org.flight.backend.flight;

import org.flight.backend.config.AppProperties;
import org.flight.backend.flight.dto.FlightSummary;
import org.flight.backend.flight.model.Flight;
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
