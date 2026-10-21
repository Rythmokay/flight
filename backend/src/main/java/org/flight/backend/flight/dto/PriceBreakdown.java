package org.flight.backend.flight.dto;

import org.flight.backend.common.model.PassengerType;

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
