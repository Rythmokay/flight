package org.flight.backend.service;

import org.flight.backend.dto.request.PaymentRequest;
import org.flight.backend.dto.request.RazorpayVerifyRequest;
import org.flight.backend.dto.request.SeatAssignmentRequest;
import org.flight.backend.dto.response.BookingResponse;
import org.flight.backend.dto.response.CancellationQuote;
import org.flight.backend.dto.response.PaymentResponse;
import org.flight.backend.dto.response.RazorpayOrderResponse;
import org.flight.backend.dto.response.SeatMapResponse;
import org.flight.backend.exception.BusinessRuleException;
import org.flight.backend.model.Booking;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Post-creation operations on an existing reservation. Every operation first resolves the booking
 * and verifies the caller's access to it.
 */
@Service
public class ManageBookingService {

    private final BookingAccessService bookingAccessService;
    private final BookingService bookingService;
    private final SeatSelectionService seatSelectionService;
    private final PaymentService paymentService;
    private final CancellationService cancellationService;
    private final RazorpayCheckoutService razorpayCheckoutService;

    public ManageBookingService(BookingAccessService bookingAccessService, BookingService bookingService,
                                SeatSelectionService seatSelectionService, PaymentService paymentService,
                                CancellationService cancellationService,
                                RazorpayCheckoutService razorpayCheckoutService) {
        this.bookingAccessService = bookingAccessService;
        this.bookingService = bookingService;
        this.seatSelectionService = seatSelectionService;
        this.paymentService = paymentService;
        this.cancellationService = cancellationService;
        this.razorpayCheckoutService = razorpayCheckoutService;
    }

    @Transactional
    public RazorpayOrderResponse createRazorpayOrder(String pnr, Jwt jwt, String lastName) {
        return razorpayCheckoutService.createOrder(bookingAccessService.findBooking(pnr, jwt, lastName));
    }

    @Transactional(noRollbackFor = BusinessRuleException.class)
    public PaymentResponse verifyRazorpayPayment(String pnr, RazorpayVerifyRequest request, Jwt jwt, String lastName) {
        Booking booking = bookingAccessService.findBooking(pnr, jwt, lastName);
        PaymentService.PaymentOutcome outcome = razorpayCheckoutService.verifyAndTicket(booking, request);
        return new PaymentResponse(outcome.approved(), outcome.message(), bookingService.toResponse(booking));
    }

    @Transactional(readOnly = true)
    public BookingResponse get(String pnr, Jwt jwt, String lastName) {
        return bookingService.toResponse(bookingAccessService.findBooking(pnr, jwt, lastName));
    }

    @Transactional(readOnly = true)
    public SeatMapResponse seatMap(String pnr, Long segmentId, Jwt jwt, String lastName) {
        return seatSelectionService.getSeatMap(bookingAccessService.findBooking(pnr, jwt, lastName), segmentId);
    }

    @Transactional
    public BookingResponse assignSeats(String pnr, SeatAssignmentRequest request, Jwt jwt, String lastName) {
        Booking booking = bookingAccessService.findBooking(pnr, jwt, lastName);
        seatSelectionService.assignSeats(booking, request);
        return bookingService.toResponse(booking);
    }

    @Transactional
    public PaymentResponse pay(String pnr, PaymentRequest request, Jwt jwt, String lastName) {
        Booking booking = bookingAccessService.findBooking(pnr, jwt, lastName);
        PaymentService.PaymentOutcome outcome = paymentService.pay(booking, request);
        return new PaymentResponse(outcome.approved(), outcome.message(), bookingService.toResponse(booking));
    }

    @Transactional(readOnly = true)
    public CancellationQuote cancellationQuote(String pnr, Jwt jwt, String lastName) {
        return cancellationService.quote(bookingAccessService.findBooking(pnr, jwt, lastName));
    }

    @Transactional
    public BookingResponse cancel(String pnr, Jwt jwt, String lastName) {
        Booking booking = bookingAccessService.findBooking(pnr, jwt, lastName);
        cancellationService.cancel(booking);
        return bookingService.toResponse(booking);
    }
}
