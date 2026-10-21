package org.flight.backend.payment.gateway;

import org.flight.backend.common.util.ReferenceGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Sandbox gateway used in development. Follows common test-card conventions:
 * <ul>
 *   <li>cards ending in 0002 are declined by the issuer</li>
 *   <li>cards ending in 9995 are declined for insufficient funds</li>
 *   <li>the UPI ID {@code failure@upi} is declined</li>
 * </ul>
 * Every other valid instrument is approved.
 */
@Component
public class SimulatedPaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(SimulatedPaymentGateway.class);

    @Override
    public GatewayResult charge(ChargeRequest request) {
        String reference = "TXN" + ReferenceGenerator.alphanumeric(12);
        String token = request.instrumentToken();
        log.info("Sandbox charge {} {} for {} via {}", request.amount(), request.currency(),
                request.merchantReference(), request.method());

        if (token.endsWith("0002")) {
            return GatewayResult.declined(reference, "Your card was declined by the issuing bank");
        }
        if (token.endsWith("9995")) {
            return GatewayResult.declined(reference, "Insufficient funds on this card");
        }
        if (token.equalsIgnoreCase("failure@upi")) {
            return GatewayResult.declined(reference, "The UPI collect request was declined");
        }
        return GatewayResult.approved(reference);
    }

    @Override
    public GatewayResult refund(String transactionReference, BigDecimal amount) {
        log.info("Sandbox refund {} against {}", amount, transactionReference);
        return GatewayResult.approved("RFD" + ReferenceGenerator.alphanumeric(12));
    }
}
