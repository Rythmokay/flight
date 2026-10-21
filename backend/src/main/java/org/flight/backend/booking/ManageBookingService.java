package org.flight.backend.booking;

import org.flight.backend.booking.dto.BookingResponse;
import org.flight.backend.booking.dto.CancellationQuote;
import org.flight.backend.booking.dto.SeatAssignmentRequest;
import org.flight.backend.booking.model.Booking;
import org.flight.backend.payment.PaymentService;
import org.flight.backend.payment.dto.PaymentRequest;
import org.flight.backend.payment.dto.PaymentResponse;
import org.flight.backend.seat.SeatSelectionService;
import org.flight.backend.seat.dto.SeatMapResponse;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Post-creation operations on an existing reservation. Every operation first resolves the booking
 * and verifies the caller's access to it.
 */
@Service
public class ManageBookingService {

    private final BookingAccessService accessService;
    private final BookingService bookingService;
    private final SeatSelectionService seatSelectionService;
    private final PaymentService paymentService;
    private final CancellationService cancellationService;

    public ManageBookingService(BookingAccessService accessService, BookingService bookingService,
                                SeatSelectionService seatSelectionService, PaymentService paymentService,
                                CancellationService cancellationService) {
        this.accessService = accessService;
        this.bookingService = bookingService;
        this.seatSelectionService = seatSelectionService;
        this.paymentService = paymentService;
        this.cancellationService = cancellationService;
    }

    @Transactional(readOnly = true)
    public BookingResponse get(String pnr, Jwt jwt, String lastName) {
        return bookingService.toResponse(accessService.resolve(pnr, jwt, lastName));
    }

    @Transactional(readOnly = true)
    public SeatMapResponse seatMap(String pnr, Long segmentId, Jwt jwt, String lastName) {
        return seatSelectionService.seatMap(accessService.resolve(pnr, jwt, lastName), segmentId);
    }

    @Transactional
    public BookingResponse assignSeats(String pnr, SeatAssignmentRequest request, Jwt jwt, String lastName) {
        Booking booking = accessService.resolve(pnr, jwt, lastName);
        seatSelectionService.assign(booking, request);
        return bookingService.toResponse(booking);
    }

    @Transactional
    public PaymentResponse pay(String pnr, PaymentRequest request, Jwt jwt, String lastName) {
        Booking booking = accessService.resolve(pnr, jwt, lastName);
        PaymentService.PaymentOutcome outcome = paymentService.pay(booking, request);
        return new PaymentResponse(outcome.approved(), outcome.message(), bookingService.toResponse(booking));
    }

    @Transactional(readOnly = true)
    public CancellationQuote cancellationQuote(String pnr, Jwt jwt, String lastName) {
        return cancellationService.quote(accessService.resolve(pnr, jwt, lastName));
    }

    @Transactional
    public BookingResponse cancel(String pnr, Jwt jwt, String lastName) {
        Booking booking = accessService.resolve(pnr, jwt, lastName);
        cancellationService.cancel(booking);
        return bookingService.toResponse(booking);
    }
}
