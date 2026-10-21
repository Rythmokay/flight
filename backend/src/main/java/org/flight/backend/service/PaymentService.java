package org.flight.backend.service;

import org.flight.backend.client.ChargeRequest;
import org.flight.backend.client.GatewayResult;
import org.flight.backend.client.PaymentGateway;
import org.flight.backend.client.RazorpayClient;
import org.flight.backend.config.AppProperties;
import org.flight.backend.dto.request.PaymentRequest;
import org.flight.backend.exception.BusinessRuleException;
import org.flight.backend.model.Booking;
import org.flight.backend.model.Payment;
import org.flight.backend.model.enums.BookingStatus;
import org.flight.backend.model.enums.PaymentProvider;
import org.flight.backend.model.enums.PaymentStatus;
import org.flight.backend.repository.PaymentRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;

@Service
public class PaymentService {

    private static final Map<String, String> NET_BANKING_BANKS = Map.of(
            "HDFC", "HDFC Bank",
            "ICICI", "ICICI Bank",
            "SBI", "State Bank of India",
            "AXIS", "Axis Bank",
            "KOTAK", "Kotak Mahindra Bank");

    private final PaymentRepository paymentRepository;
    private final PaymentGateway gateway;
    private final CardValidator cardValidator;
    private final TicketingService ticketingService;
    private final BookingRules bookingRules;
    private final RazorpayClient razorpay;
    private final AppProperties properties;

    public PaymentService(PaymentRepository paymentRepository, PaymentGateway gateway, CardValidator cardValidator,
                          TicketingService ticketingService, BookingRules bookingRules, RazorpayClient razorpay,
                          AppProperties properties) {
        this.paymentRepository = paymentRepository;
        this.gateway = gateway;
        this.cardValidator = cardValidator;
        this.ticketingService = ticketingService;
        this.bookingRules = bookingRules;
        this.razorpay = razorpay;
        this.properties = properties;
    }

    /**
     * Charges the booking total and issues tickets on approval. A declined payment is recorded and
     * reported without an exception so the customer can retry while the hold is still valid.
     */
    public PaymentOutcome pay(Booking booking, PaymentRequest request) {
        if (properties.payments().razorpayEnabled()) {
            throw new BusinessRuleException("USE_RAZORPAY", "Please complete payment through Razorpay checkout");
        }
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            throw new BusinessRuleException("ALREADY_PAID", "This booking has already been paid for and ticketed");
        }
        if (!bookingRules.canPay(booking, Instant.now())) {
            throw new BusinessRuleException("HOLD_EXPIRED",
                    "Your seats were held for a limited time and the hold has now expired. Please start a new booking.");
        }

        Instrument instrument = resolveInstrument(request);
        BigDecimal amount = booking.getTotalAmount();
        GatewayResult result = gateway.charge(new ChargeRequest(booking.getPnr(), request.method(),
                instrument.token(), amount, booking.getCurrency()));

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setMethod(request.method());
        payment.setInstrument(instrument.display());
        payment.setAmount(amount);
        payment.setCurrency(booking.getCurrency());
        payment.setTransactionReference(result.reference());
        payment.setStatus(result.approved() ? PaymentStatus.SUCCEEDED : PaymentStatus.FAILED);
        payment.setFailureReason(result.declineReason());
        paymentRepository.save(payment);

        if (result.approved()) {
            ticketingService.issueTickets(booking);
            return new PaymentOutcome(true, "Payment successful. Your e-tickets have been issued.", payment);
        }
        return new PaymentOutcome(false, result.declineReason(), payment);
    }

    public Optional<Payment> latestSettledPayment(Booking booking) {
        if (booking.getId() == null) {
            return Optional.empty();
        }
        return paymentRepository.findFirstByBookingIdAndStatusInOrderByCreatedAtDesc(booking.getId(),
                EnumSet.of(PaymentStatus.SUCCEEDED, PaymentStatus.REFUNDED, PaymentStatus.PARTIALLY_REFUNDED));
    }

    public void refund(Booking booking, BigDecimal amount) {
        Payment payment = latestSettledPayment(booking)
                .orElseThrow(() -> new BusinessRuleException("NO_PAYMENT", "No payment found to refund"));
        if (amount.signum() > 0) {
            if (payment.getProvider() == PaymentProvider.RAZORPAY) {
                razorpay.refund(payment.getProviderPaymentId(), amount);
            } else {
                GatewayResult result = gateway.refund(payment.getTransactionReference(), amount);
                if (!result.approved()) {
                    throw new BusinessRuleException("REFUND_FAILED", "We could not process your refund. Please contact us.");
                }
            }
        }
        payment.setRefundedAmount(amount);
        payment.setStatus(amount.compareTo(payment.getAmount()) >= 0
                ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED);
    }

    private Instrument resolveInstrument(PaymentRequest request) {
        return switch (request.method()) {
            case CARD -> {
                if (request.card() == null) {
                    throw new BusinessRuleException("CARD_REQUIRED", "Enter your card details");
                }
                String brand = cardValidator.validateAndDetectBrand(request.card());
                String digits = request.card().digits();
                yield new Instrument(digits, brand + " •••• " + digits.substring(digits.length() - 4));
            }
            case UPI -> {
                if (request.upiId() == null || request.upiId().isBlank()) {
                    throw new BusinessRuleException("UPI_REQUIRED", "Enter your UPI ID");
                }
                yield new Instrument(request.upiId().trim(), "UPI " + request.upiId().trim());
            }
            case NET_BANKING -> {
                String bank = request.bankCode() == null ? null : NET_BANKING_BANKS.get(request.bankCode());
                if (bank == null) {
                    throw new BusinessRuleException("BANK_REQUIRED", "Select your bank");
                }
                yield new Instrument(request.bankCode(), "Net banking - " + bank);
            }
            case WALLET, OTHER -> throw new BusinessRuleException("METHOD_UNSUPPORTED",
                    "This payment method is not available in sandbox mode");
        };
    }

    private record Instrument(String token, String display) {
    }

    public record PaymentOutcome(boolean approved, String message, Payment payment) {
    }
}
