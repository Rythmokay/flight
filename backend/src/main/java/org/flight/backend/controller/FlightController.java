package org.flight.backend.controller;

import org.flight.backend.dto.request.FlightSearchRequest;
import org.flight.backend.dto.response.FlightSearchResponse;
import org.flight.backend.dto.response.FlightStatusResponse;
import org.flight.backend.dto.response.LowFareDay;
import org.flight.backend.exception.BusinessRuleException;
import org.flight.backend.model.enums.CabinClass;
import org.flight.backend.service.FlightSearchService;
import org.flight.backend.service.FlightStatusService;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
