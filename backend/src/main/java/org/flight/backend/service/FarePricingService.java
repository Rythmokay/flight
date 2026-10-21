package org.flight.backend.service;

import org.flight.backend.dto.response.PriceBreakdown;
import org.flight.backend.dto.response.TaxLine;
import org.flight.backend.model.Flight;
import org.flight.backend.model.FlightFare;
import org.flight.backend.model.enums.PassengerType;
import org.flight.backend.util.Money;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Prices a fare for a passenger type, applying child/infant discounts and
 * government taxes and airport charges.
 */
@Service
public class FarePricingService {

    private static final int CHILD_FARE_PERCENT = 90;
    private static final int INFANT_FARE_PERCENT = 10;
    private static final BigDecimal INFANT_MINIMUM_FARE = BigDecimal.valueOf(1_250);
    private static final int GST_PERCENT = 5;

    public PriceBreakdown price(FlightFare fare, PassengerType type) {
        Flight flight = fare.getFlight();
        BigDecimal base = baseFareFor(fare.getBaseFare(), type);

        List<TaxLine> taxes = new ArrayList<>();
        taxes.add(new TaxLine("Goods and Services Tax", Money.percentOf(base, GST_PERCENT)));
        if (type != PassengerType.INF) {
            boolean international = flight.isInternational();
            taxes.add(new TaxLine("User Development Fee", BigDecimal.valueOf(international ? 1_450 : 620)));
            taxes.add(new TaxLine("Aviation Security Fee", BigDecimal.valueOf(international ? 524 : 236)));
        }

        BigDecimal taxTotal = BigDecimal.ZERO;
        for (TaxLine tax : taxes) {
            taxTotal = taxTotal.add(tax.amount());
        }
        return new PriceBreakdown(type, base, taxTotal, base.add(taxTotal), taxes);
    }

    private BigDecimal baseFareFor(BigDecimal adultBase, PassengerType type) {
        return switch (type) {
            case ADT -> Money.round(adultBase);
            case CHD -> Money.percentOf(adultBase, CHILD_FARE_PERCENT);
            case INF -> Money.percentOf(adultBase, INFANT_FARE_PERCENT).max(INFANT_MINIMUM_FARE);
        };
    }
}
