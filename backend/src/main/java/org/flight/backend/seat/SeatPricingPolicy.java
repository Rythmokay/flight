package org.flight.backend.seat;

import org.flight.backend.flight.model.FareFamily;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Advance seat selection charges, which depend on the seat type and the fare family's entitlements.
 */
@Component
public class SeatPricingPolicy {

    public BigDecimal priceFor(SeatType seatType, FareFamily fareFamily) {
        return switch (seatType) {
            case BUSINESS -> BigDecimal.ZERO;
            case STANDARD -> fareFamily.isStandardSeatIncluded() ? BigDecimal.ZERO : seatType.getListPrice();
            case PREFERRED, EXTRA_LEGROOM ->
                    fareFamily.isPreferredSeatIncluded() ? BigDecimal.ZERO : seatType.getListPrice();
        };
    }
}
