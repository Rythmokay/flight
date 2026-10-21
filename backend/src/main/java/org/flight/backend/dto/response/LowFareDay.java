package org.flight.backend.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LowFareDay(LocalDate date, BigDecimal lowestAdultFare) {
}
