package org.flight.backend.seat;

import java.math.BigDecimal;

public enum SeatType {
    STANDARD("Standard", BigDecimal.valueOf(350)),
    PREFERRED("Preferred", BigDecimal.valueOf(750)),
    EXTRA_LEGROOM("Extra legroom", BigDecimal.valueOf(1_250)),
    BUSINESS("Business", BigDecimal.ZERO);

    private final String displayName;
    private final BigDecimal listPrice;

    SeatType(String displayName, BigDecimal listPrice) {
        this.displayName = displayName;
        this.listPrice = listPrice;
    }

    public String getDisplayName() {
        return displayName;
    }

    public BigDecimal getListPrice() {
        return listPrice;
    }
}
