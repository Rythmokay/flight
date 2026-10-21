package org.flight.backend.controller;

import org.flight.backend.dto.request.CreateBookingRequest;
import org.flight.backend.dto.request.PaymentRequest;
import org.flight.backend.dto.request.RazorpayOrderRequest;
import org.flight.backend.dto.request.RazorpayVerifyRequest;
import org.flight.backend.dto.request.SeatAssignmentRequest;
import org.flight.backend.dto.response.BookingListItem;
import org.flight.backend.dto.response.BookingResponse;
import org.flight.backend.dto.response.CancellationQuote;
import org.flight.backend.dto.response.PaymentResponse;
import org.flight.backend.dto.response.RazorpayOrderResponse;
import org.flight.backend.dto.response.SeatMapResponse;
import org.flight.backend.service.BookingService;
import org.flight.backend.service.ManageBookingService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Reservation endpoints. Creating and listing bookings requires a signed-in member; operations on a
 * specific record locator are also available to guests who supply a passenger's last name.
 */
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final ManageBookingService manageBookingService;

    public BookingController(BookingService bookingService, ManageBookingService manageBookingService) {
        this.bookingService = bookingService;
        this.manageBookingService = manageBookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateBookingRequest request) {
        return bookingService.create(Long.valueOf(jwt.getSubject()), request);
    }

    @GetMapping
    public List<BookingListItem> myBookings(@AuthenticationPrincipal Jwt jwt) {
        return bookingService.listForUser(Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/{pnr}")
    public BookingResponse get(@PathVariable String pnr,
                               @RequestParam(required = false) String lastName,
                               @AuthenticationPrincipal Jwt jwt) {
        return manageBookingService.get(pnr, jwt, lastName);
    }

    @GetMapping("/{pnr}/segments/{segmentId}/seat-map")
    public SeatMapResponse seatMap(@PathVariable String pnr,
                                   @PathVariable Long segmentId,
                                   @RequestParam(required = false) String lastName,
                                   @AuthenticationPrincipal Jwt jwt) {
        return manageBookingService.seatMap(pnr, segmentId, jwt, lastName);
    }

    @PutMapping("/{pnr}/seats")
    public BookingResponse assignSeats(@PathVariable String pnr,
                                       @RequestParam(required = false) String lastName,
                                       @Valid @RequestBody SeatAssignmentRequest request,
                                       @AuthenticationPrincipal Jwt jwt) {
        return manageBookingService.assignSeats(pnr, request, jwt, lastName);
    }

    @PostMapping("/{pnr}/payment")
    public PaymentResponse pay(@PathVariable String pnr,
                               @RequestParam(required = false) String lastName,
                               @Valid @RequestBody PaymentRequest request,
                               @AuthenticationPrincipal Jwt jwt) {
        return manageBookingService.pay(pnr, request, jwt, lastName);
    }

    @PostMapping("/{pnr}/payment/razorpay-order")
    public RazorpayOrderResponse createRazorpayOrder(@PathVariable String pnr,
                                                     @RequestParam(required = false) String lastName,
                                                     @Valid @RequestBody RazorpayOrderRequest request,
                                                     @AuthenticationPrincipal Jwt jwt) {
        return manageBookingService.createRazorpayOrder(pnr, jwt, lastName);
    }

    @PostMapping("/{pnr}/payment/razorpay-verify")
    public PaymentResponse verifyRazorpayPayment(@PathVariable String pnr,
                                                 @RequestParam(required = false) String lastName,
                                                 @Valid @RequestBody RazorpayVerifyRequest request,
                                                 @AuthenticationPrincipal Jwt jwt) {
        return manageBookingService.verifyRazorpayPayment(pnr, request, jwt, lastName);
    }

    @GetMapping("/{pnr}/cancellation-quote")
    public CancellationQuote cancellationQuote(@PathVariable String pnr,
                                               @RequestParam(required = false) String lastName,
                                               @AuthenticationPrincipal Jwt jwt) {
        return manageBookingService.cancellationQuote(pnr, jwt, lastName);
    }

    @PostMapping("/{pnr}/cancel")
    public BookingResponse cancel(@PathVariable String pnr,
                                  @RequestParam(required = false) String lastName,
                                  @AuthenticationPrincipal Jwt jwt) {
        return manageBookingService.cancel(pnr, jwt, lastName);
    }
}
