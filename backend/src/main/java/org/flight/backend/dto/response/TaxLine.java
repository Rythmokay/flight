package org.flight.backend.dto.response;

import java.math.BigDecimal;

public record TaxLine(String description, BigDecimal amount) {
}
