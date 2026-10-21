package org.flight.backend.flight.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LowFareDay(LocalDate date, BigDecimal lowestAdultFare) {
}
