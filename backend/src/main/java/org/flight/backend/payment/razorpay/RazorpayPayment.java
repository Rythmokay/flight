package org.flight.backend.payment.razorpay;

import java.util.Map;

/**
 * The fields of a Razorpay payment entity this application relies on.
 *
 * @param amount amount in the smallest currency unit (paise)
 * @param status created, authorized, captured, refunded or failed
 * @param method card, upi, netbanking, wallet, emi, ...
 */
public record RazorpayPayment(String id, String orderId, long amount, String currency, String status, String method,
                              String vpa, String bank, String wallet, String cardNetwork, String cardLast4,
                              String errorDescription) {

    @SuppressWarnings("unchecked")
    static RazorpayPayment from(Map<String, Object> body) {
        Map<String, Object> card = body.get("card") instanceof Map<?, ?> c ? (Map<String, Object>) c : Map.of();
        return new RazorpayPayment(
                (String) body.get("id"),
                (String) body.get("order_id"),
                ((Number) body.get("amount")).longValue(),
                (String) body.get("currency"),
                (String) body.get("status"),
                (String) body.get("method"),
                (String) body.get("vpa"),
                (String) body.get("bank"),
                (String) body.get("wallet"),
                (String) card.get("network"),
                (String) card.get("last4"),
                (String) body.get("error_description"));
    }

    public boolean isCaptured() {
        return "captured".equals(status);
    }

    public boolean isAuthorized() {
        return "authorized".equals(status);
    }
}
