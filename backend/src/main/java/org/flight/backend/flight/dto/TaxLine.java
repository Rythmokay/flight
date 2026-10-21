package org.flight.backend.flight.dto;

import java.math.BigDecimal;

public record TaxLine(String description, BigDecimal amount) {
}
