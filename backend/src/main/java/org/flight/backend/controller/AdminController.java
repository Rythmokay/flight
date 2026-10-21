package org.flight.backend.controller;

import org.flight.backend.dto.request.UpdateFlightRequest;
import org.flight.backend.dto.response.AdminFlightRow;
import org.flight.backend.dto.response.BookingListItem;
import org.flight.backend.dto.response.DashboardStats;
import org.flight.backend.model.enums.BookingStatus;
import org.flight.backend.service.AdminService;

import jakarta.validation.Valid;
import org.springframework.data.web.PagedModel;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public DashboardStats dashboard() {
        return adminService.dashboard();
    }

    @GetMapping("/flights")
    public List<AdminFlightRow> flights(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return adminService.flights(date);
    }

    @PatchMapping("/flights/{id}")
    public AdminFlightRow updateFlight(@PathVariable Long id, @Valid @RequestBody UpdateFlightRequest request) {
        return adminService.updateFlight(id, request);
    }

    @GetMapping("/bookings")
    public PagedModel<BookingListItem> bookings(@RequestParam(required = false) BookingStatus status,
                                          @RequestParam(required = false) String q,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "20") int size) {
        return new PagedModel<>(adminService.bookings(status, q, page, Math.min(size, 100)));
    }
}
