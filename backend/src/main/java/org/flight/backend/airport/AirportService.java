package org.flight.backend.airport;

import org.flight.backend.airport.dto.AirportResponse;
import org.flight.backend.common.exception.ResourceNotFoundException;
import org.flight.backend.flight.FlightRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class AirportService {

    private static final int MAX_RESULTS = 10;

    private final AirportRepository airportRepository;
    private final FlightRepository flightRepository;

    public AirportService(AirportRepository airportRepository, FlightRepository flightRepository) {
        this.airportRepository = airportRepository;
        this.flightRepository = flightRepository;
    }

    /** Airports with non-stop service from the given origin on sale today or later. */
    public List<AirportResponse> destinationsFrom(String originCode) {
        return flightRepository.findDestinationsServedFrom(getByCode(originCode).getIataCode(), LocalDate.now()).stream()
                .sorted(Comparator.comparing(Airport::getCity))
                .map(AirportResponse::from)
                .toList();
    }

    public List<AirportResponse> search(String query) {
        List<Airport> airports = (query == null || query.isBlank())
                ? airportRepository.findAllByOrderByCityAsc()
                : airportRepository.search(query.trim()).stream().limit(MAX_RESULTS).toList();
        return airports.stream().map(AirportResponse::from).toList();
    }

    public Airport getByCode(String iataCode) {
        String code = iataCode.trim().toUpperCase(Locale.ROOT);
        return airportRepository.findById(code)
                .orElseThrow(() -> ResourceNotFoundException.of("Airport", code));
    }
}
