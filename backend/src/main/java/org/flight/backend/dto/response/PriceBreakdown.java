package org.flight.backend.dto.response;

import org.flight.backend.model.enums.PassengerType;

import java.math.BigDecimal;
import java.util.List;

public record PriceBreakdown(
        PassengerType passengerType,
        BigDecimal baseFare,
        BigDecimal taxes,
        BigDecimal total,
        List<TaxLine> taxLines
) {
}
