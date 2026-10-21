package org.flight.backend.payment.razorpay;

import org.flight.backend.booking.BookingRules;
import org.flight.backend.booking.TicketingService;
import org.flight.backend.booking.model.Booking;
import org.flight.backend.booking.model.BookingStatus;
import org.flight.backend.booking.model.Passenger;
import org.flight.backend.common.exception.BusinessRuleException;
import org.flight.backend.config.AppProperties;
import org.flight.backend.payment.*;
import org.flight.backend.payment.dto.RazorpayOrderResponse;
import org.flight.backend.payment.dto.RazorpayVerifyRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;

/**
 * Razorpay Standard Checkout:
 * <ol>
 *   <li>{@link #createOrder} creates a Razorpay order for the booking total and records a pending payment;</li>
 *   <li>the customer pays in Razorpay's checkout window (card data never reaches this server);</li>
 *   <li>{@link #verifyAndTicket} checks the returned signature, confirms the payment with Razorpay and
 *       issues e-tickets.</li>
 * </ol>
 */
@Service
public class RazorpayCheckoutService {

    private static final Logger log = LoggerFactory.getLogger(RazorpayCheckoutService.class);

    /** Razorpay reports net banking banks by their IFSC prefix. */
    private static final Map<String, String> BANK_NAMES = Map.ofEntries(
            Map.entry("SBIN", "State Bank of India"), Map.entry("HDFC", "HDFC Bank"), Map.entry("ICIC", "ICICI Bank"),
            Map.entry("UTIB", "Axis Bank"), Map.entry("KKBK", "Kotak Mahindra Bank"), Map.entry("BARB", "Bank of Baroda"),
            Map.entry("PUNB", "Punjab National Bank"), Map.entry("CNRB", "Canara Bank"), Map.entry("UBIN", "Union Bank of India"),
            Map.entry("IBKL", "IDBI Bank"), Map.entry("YESB", "Yes Bank"), Map.entry("INDB", "IndusInd Bank"));

    private final RazorpayClient razorpay;
    private final PaymentRepository paymentRepository;
    private final TicketingService ticketingService;
    private final BookingRules bookingRules;
    private final AppProperties properties;

    public RazorpayCheckoutService(RazorpayClient razorpay, PaymentRepository paymentRepository,
                                   TicketingService ticketingService, BookingRules bookingRules,
                                   AppProperties properties) {
        this.razorpay = razorpay;
        this.paymentRepository = paymentRepository;
        this.ticketingService = ticketingService;
        this.bookingRules = bookingRules;
        this.properties = properties;
    }

    public RazorpayOrderResponse createOrder(Booking booking) {
        requireRazorpay();
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            throw new BusinessRuleException("ALREADY_PAID", "This booking has already been paid for and ticketed");
        }
        if (!bookingRules.canPay(booking, Instant.now())) {
            throw new BusinessRuleException("HOLD_EXPIRED",
                    "Your seats were held for a limited time and the hold has now expired. Please start a new booking.");
        }

        String orderId = razorpay.createOrder(booking.getPnr(), booking.getTotalAmount(), booking.getCurrency(),
                Map.of("pnr", booking.getPnr()));

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setProvider(PaymentProvider.RAZORPAY);
        payment.setInstrument("Razorpay Checkout");
        payment.setAmount(booking.getTotalAmount());
        payment.setCurrency(booking.getCurrency());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setProviderOrderId(orderId);
        paymentRepository.save(payment);

        Passenger lead = booking.getPassengers().getFirst();
        return new RazorpayOrderResponse(
                razorpay.keyId(),
                orderId,
                RazorpayClient.toSubunits(booking.getTotalAmount()),
                booking.getCurrency(),
                properties.airline().name(),
                "Booking " + booking.getPnr(),
                lead.getFirstName() + " " + lead.getLastName(),
                booking.getContactEmail(),
                contactFor(booking));
    }

    public PaymentService.PaymentOutcome verifyAndTicket(Booking booking, RazorpayVerifyRequest request) {
        requireRazorpay();
        Payment payment = paymentRepository.findByProviderOrderId(request.razorpayOrderId())
                .filter(p -> p.getBooking().getId().equals(booking.getId()))
                .orElseThrow(() -> new BusinessRuleException("UNKNOWN_ORDER", "This payment does not belong to the booking",
                        HttpStatus.BAD_REQUEST));

        if (payment.getStatus() == PaymentStatus.SUCCEEDED) {
            return new PaymentService.PaymentOutcome(true, "Payment already confirmed.", payment);
        }
        if (!RazorpaySignature.isValid(request.razorpayOrderId(), request.razorpayPaymentId(),
                request.razorpaySignature(), razorpay.keySecret())) {
            log.warn("Rejected Razorpay payment {} for {}: signature mismatch", request.razorpayPaymentId(), booking.getPnr());
            throw new BusinessRuleException("INVALID_SIGNATURE", "We could not verify this payment. You have not been charged twice; please contact us if money was debited.",
                    HttpStatus.BAD_REQUEST);
        }

        // Never trust the browser alone: confirm order, amount and status with Razorpay.
        RazorpayPayment rp = razorpay.fetchPayment(request.razorpayPaymentId());
        long expected = RazorpayClient.toSubunits(payment.getAmount());
        if (!request.razorpayOrderId().equals(rp.orderId()) || rp.amount() != expected) {
            throw new BusinessRuleException("PAYMENT_MISMATCH", "The payment does not match this booking", HttpStatus.BAD_REQUEST);
        }
        if (rp.isAuthorized()) {
            rp = razorpay.capture(rp.id(), expected, payment.getCurrency());
        }
        if (!rp.isCaptured()) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(rp.errorDescription());
            return new PaymentService.PaymentOutcome(false,
                    rp.errorDescription() != null ? rp.errorDescription() : "The payment was not completed.", payment);
        }

        payment.setProviderPaymentId(rp.id());
        payment.setTransactionReference(rp.id());
        payment.setMethod(methodOf(rp));
        payment.setInstrument(describe(rp));

        // The seat hold may have lapsed while the customer was paying: refund rather than ticket released seats.
        if (booking.getStatus() != BookingStatus.HELD) {
            String refundId = razorpay.refund(rp.id(), payment.getAmount());
            payment.setStatus(PaymentStatus.REFUNDED);
            payment.setRefundedAmount(payment.getAmount());
            log.info("Refunded late payment {} for {} ({})", rp.id(), booking.getPnr(), refundId);
            throw new BusinessRuleException("HOLD_EXPIRED", "Your seat hold expired before payment completed. "
                    + "The full amount has been refunded to your original payment method.");
        }

        payment.setStatus(PaymentStatus.SUCCEEDED);
        ticketingService.issueTickets(booking);
        return new PaymentService.PaymentOutcome(true, "Payment successful. Your e-tickets have been issued.", payment);
    }

    /** Checkout prefills Indian numbers from the bare 10-digit number; others keep their country code. */
    private static String contactFor(Booking booking) {
        return "+91".equals(booking.getContactPhoneCountryCode())
                ? booking.getContactPhone()
                : booking.getContactPhoneCountryCode() + booking.getContactPhone();
    }

    private void requireRazorpay() {
        if (!properties.payments().razorpayEnabled() || !razorpay.isConfigured()) {
            throw new BusinessRuleException("RAZORPAY_DISABLED", "Razorpay payments are not enabled",
                    HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private static PaymentMethod methodOf(RazorpayPayment rp) {
        return switch (rp.method() == null ? "" : rp.method()) {
            case "card", "emi" -> PaymentMethod.CARD;
            case "upi" -> PaymentMethod.UPI;
            case "netbanking" -> PaymentMethod.NET_BANKING;
            case "wallet" -> PaymentMethod.WALLET;
            default -> PaymentMethod.OTHER;
        };
    }

    private static String describe(RazorpayPayment rp) {
        String method = rp.method() == null ? "" : rp.method();
        return switch (method) {
            case "card", "emi" -> (rp.cardNetwork() != null ? rp.cardNetwork() : "Card")
                    + (rp.cardLast4() != null ? " •••• " + rp.cardLast4() : "");
            case "upi" -> "UPI" + (rp.vpa() != null ? " " + rp.vpa() : "");
            case "netbanking" -> "Net banking" + (rp.bank() != null ? " - " + BANK_NAMES.getOrDefault(rp.bank(), rp.bank()) : "");
            case "wallet" -> "Wallet" + (rp.wallet() != null ? " - " + capitalise(rp.wallet()) : "");
            default -> "Razorpay";
        };
    }

    private static String capitalise(String value) {
        return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
    }
}
