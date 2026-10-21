package org.flight.backend.dto.response;

/**
 * Everything Razorpay Checkout needs to open for a booking.
 *
 * @param amount amount in paise
 */
public record RazorpayOrderResponse(
        String keyId,
        String orderId,
        long amount,
        String currency,
        String merchantName,
        String description,
        String customerName,
        String customerEmail,
        String customerContact
) {
}
