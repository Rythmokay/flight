package org.flight.backend.model.enums;

import java.math.BigDecimal;

/** Kinds of seat, and the price charged when a fare does not include that seat for free. */
public enum SeatType {

    /** A normal Economy seat. */
    STANDARD("Standard", 350),

    /** An Economy seat near the front, so you get off the aircraft sooner. */
    PREFERRED("Preferred", 750),

    /** An exit row seat with more room for your legs. */
    EXTRA_LEGROOM("Extra legroom", 1_250),

    /** Every Business seat is included in the Business fare. */
    BUSINESS("Business", 0);

    /** The name shown to customers. */
    private final String displayName;

    /** Price in rupees. */
    private final BigDecimal listPrice;

    SeatType(String displayName, int priceInRupees) {
        this.displayName = displayName;
        this.listPrice = BigDecimal.valueOf(priceInRupees);
    }

    public String getDisplayName() {
        return displayName;
    }

    public BigDecimal getListPrice() {
        return listPrice;
    }
}
