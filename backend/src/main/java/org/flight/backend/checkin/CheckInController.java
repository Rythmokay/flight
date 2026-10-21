package org.flight.backend.checkin;

import jakarta.validation.Valid;
import org.flight.backend.checkin.dto.BoardingPassResponse;
import org.flight.backend.checkin.dto.CheckInOverview;
import org.flight.backend.checkin.dto.CheckInRetrieveRequest;
import org.flight.backend.checkin.dto.CheckInSubmitRequest;
import org.springframework.web.bind.annotation.*;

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
        return checkInService.retrieve(request);
    }

    @PostMapping("/{pnr}/segments/{segmentId}")
    public List<BoardingPassResponse> checkIn(@PathVariable String pnr,
                                              @PathVariable Long segmentId,
                                              @Valid @RequestBody CheckInSubmitRequest request) {
        return checkInService.checkIn(pnr, segmentId, request);
    }

    @GetMapping("/{pnr}/boarding-passes")
    public List<BoardingPassResponse> boardingPasses(@PathVariable String pnr, @RequestParam String lastName) {
        return checkInService.boardingPasses(pnr, lastName);
    }
}
