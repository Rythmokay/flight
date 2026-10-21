package org.flight.backend.payment.dto;

import org.flight.backend.payment.PaymentProvider;

/** Tells the web client which checkout to show. The key id is public by design; the secret never leaves the server. */
public record PaymentConfigResponse(PaymentProvider provider, String razorpayKeyId, boolean testMode) {
}
