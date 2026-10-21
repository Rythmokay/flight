package org.flight.backend.client;

public record GatewayResult(boolean approved, String reference, String declineReason) {

    public static GatewayResult approved(String reference) {
        return new GatewayResult(true, reference, null);
    }

    public static GatewayResult declined(String reference, String reason) {
        return new GatewayResult(false, reference, reason);
    }
}
