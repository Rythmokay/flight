package org.flight.backend.payment.razorpay;

import org.flight.backend.common.exception.BusinessRuleException;
import org.flight.backend.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Thin client for the Razorpay REST API (orders, payments, refunds), authenticated with the
 * API key id and secret using HTTP Basic auth.
 */
@Component
public class RazorpayClient {

    private static final Logger log = LoggerFactory.getLogger(RazorpayClient.class);
    private static final ParameterizedTypeReference<Map<String, Object>> JSON = new ParameterizedTypeReference<>() {
    };

    private final AppProperties.Razorpay credentials;
    private final RestClient restClient;

    public RazorpayClient(AppProperties properties) {
        this.credentials = properties.payments().razorpay();
        this.restClient = RestClient.builder()
                .baseUrl("https://api.razorpay.com/v1")
                .defaultHeaders(headers -> {
                    if (isConfigured()) {
                        headers.setBasicAuth(credentials.keyId(), credentials.keySecret());
                    }
                })
                .build();
    }

    public boolean isConfigured() {
        return credentials != null && hasText(credentials.keyId()) && hasText(credentials.keySecret());
    }

    public String keyId() {
        return credentials.keyId();
    }

    public String keySecret() {
        return credentials.keySecret();
    }

    /** Creates an order; returns the Razorpay order id (order_xxx). */
    public String createOrder(String receipt, BigDecimal amount, String currency, Map<String, String> notes) {
        Map<String, Object> order = call("create order", () -> restClient.post().uri("/orders")
                .body(Map.of("amount", toSubunits(amount), "currency", currency, "receipt", receipt, "notes", notes))
                .retrieve().body(JSON));
        return (String) order.get("id");
    }

    public RazorpayPayment fetchPayment(String paymentId) {
        return RazorpayPayment.from(call("fetch payment", () -> restClient.get()
                .uri("/payments/{id}?expand[]=card", paymentId)
                .retrieve().body(JSON)));
    }

    /** Captures an authorised payment (only needed when automatic capture is off on the account). */
    public RazorpayPayment capture(String paymentId, long amountSubunits, String currency) {
        return RazorpayPayment.from(call("capture payment", () -> restClient.post()
                .uri("/payments/{id}/capture", paymentId)
                .body(Map.of("amount", amountSubunits, "currency", currency))
                .retrieve().body(JSON)));
    }

    /** Refunds all or part of a captured payment; returns the refund id (rfnd_xxx). */
    public String refund(String paymentId, BigDecimal amount) {
        Map<String, Object> refund = call("refund payment", () -> restClient.post()
                .uri("/payments/{id}/refund", paymentId)
                .body(Map.of("amount", toSubunits(amount)))
                .retrieve().body(JSON));
        return (String) refund.get("id");
    }

    public static long toSubunits(BigDecimal amount) {
        return amount.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    private <T> T call(String action, Supplier<T> request) {
        if (!isConfigured()) {
            throw new BusinessRuleException("PAYMENTS_UNAVAILABLE", "Online payments are not configured",
                    HttpStatus.SERVICE_UNAVAILABLE);
        }
        try {
            return request.get();
        } catch (RestClientException ex) {
            log.error("Razorpay {} failed: {}", action, ex.getMessage());
            throw new BusinessRuleException("PAYMENT_PROVIDER_ERROR",
                    "We couldn't reach our payment provider. Please try again in a moment.", HttpStatus.BAD_GATEWAY);
        }
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
