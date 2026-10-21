package org.flight.backend.admin;

import jakarta.validation.Valid;
import org.flight.backend.admin.dto.AdminFlightRow;
import org.flight.backend.admin.dto.DashboardStats;
import org.flight.backend.admin.dto.UpdateFlightRequest;
import org.flight.backend.booking.dto.BookingListItem;
import org.flight.backend.booking.model.BookingStatus;
import org.springframework.data.web.PagedModel;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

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
