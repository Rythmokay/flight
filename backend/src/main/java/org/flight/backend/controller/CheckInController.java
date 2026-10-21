package org.flight.backend.controller;

import org.flight.backend.dto.request.CheckInRetrieveRequest;
import org.flight.backend.dto.request.CheckInSubmitRequest;
import org.flight.backend.dto.response.BoardingPassResponse;
import org.flight.backend.dto.response.CheckInOverview;
import org.flight.backend.service.CheckInService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/check-in")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @PostMapping("/retrieve")
    public CheckInOverview retrieve(@Valid @RequestBody CheckInRetrieveRequest request) {
        return checkInService.getCheckInOverview(request);
    }

    @PostMapping("/{pnr}/segments/{segmentId}")
    public List<BoardingPassResponse> checkIn(@PathVariable String pnr,
                                              @PathVariable Long segmentId,
                                              @Valid @RequestBody CheckInSubmitRequest request) {
        return checkInService.checkIn(pnr, segmentId, request);
    }

    @GetMapping("/{pnr}/boarding-passes")
    public List<BoardingPassResponse> boardingPasses(@PathVariable String pnr, @RequestParam String lastName) {
        return checkInService.getBoardingPasses(pnr, lastName);
    }
}
