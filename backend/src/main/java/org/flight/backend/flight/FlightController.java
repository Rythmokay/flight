package org.flight.backend.flight;

import jakarta.validation.Valid;
import org.flight.backend.common.exception.BusinessRuleException;
import org.flight.backend.flight.dto.FlightSearchRequest;
import org.flight.backend.flight.dto.FlightSearchResponse;
import org.flight.backend.flight.dto.FlightStatusResponse;
import org.flight.backend.flight.dto.LowFareDay;
import org.flight.backend.flight.model.CabinClass;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightSearchService searchService;
    private final FlightStatusService statusService;

    public FlightController(FlightSearchService searchService, FlightStatusService statusService) {
        this.searchService = searchService;
        this.statusService = statusService;
    }

    @GetMapping("/search")
    public FlightSearchResponse search(@Valid @ModelAttribute FlightSearchRequest request) {
        return searchService.search(request);
    }

    @GetMapping("/low-fares")
    public List<LowFareDay> lowFares(@RequestParam String origin,
                                     @RequestParam String destination,
                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                     @RequestParam(defaultValue = "ECONOMY") CabinClass cabin) {
        return searchService.lowFareCalendar(origin, destination, date, cabin, 3);
    }

    @GetMapping("/status")
    public List<FlightStatusResponse> status(@RequestParam(required = false) String flightNumber,
                                             @RequestParam(required = false) String origin,
                                             @RequestParam(required = false) String destination,
                                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (flightNumber != null && !flightNumber.isBlank()) {
            return List.of(statusService.byFlightNumber(flightNumber, date));
        }
        if (origin == null || destination == null) {
            throw new BusinessRuleException("STATUS_CRITERIA",
                    "Enter a flight number, or both departure and arrival airports");
        }
        return statusService.byRoute(origin, destination, date);
    }
}
