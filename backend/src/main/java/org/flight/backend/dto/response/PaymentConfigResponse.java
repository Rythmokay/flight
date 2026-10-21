package org.flight.backend.dto.response;

import org.flight.backend.model.enums.PaymentProvider;

/** Tells the web client which checkout to show. The key id is public by design; the secret never leaves the server. */
public record PaymentConfigResponse(PaymentProvider provider, String razorpayKeyId, boolean testMode) {
}
