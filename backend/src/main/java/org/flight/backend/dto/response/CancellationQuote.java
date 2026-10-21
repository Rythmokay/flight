package org.flight.backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record CancellationQuote(
        String pnr,
        BigDecimal amountPaid,
        BigDecimal cancellationFees,
        BigDecimal nonRefundableCharges,
        BigDecimal refundAmount,
        String currency,
        List<String> notes
) {
}
