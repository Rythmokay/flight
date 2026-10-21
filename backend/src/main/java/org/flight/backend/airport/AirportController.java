package org.flight.backend.airport;

import org.flight.backend.airport.dto.AirportResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/airports")
public class AirportController {

    private final AirportService airportService;

    public AirportController(AirportService airportService) {
        this.airportService = airportService;
    }

    @GetMapping
    public List<AirportResponse> search(@RequestParam(name = "q", required = false) String query) {
        return airportService.search(query);
    }

    @GetMapping("/{iataCode}/destinations")
    public List<AirportResponse> destinations(@PathVariable String iataCode) {
        return airportService.destinationsFrom(iataCode);
    }

    @GetMapping("/{iataCode}")
    public AirportResponse get(@PathVariable String iataCode) {
        return AirportResponse.from(airportService.getByCode(iataCode));
    }
}
