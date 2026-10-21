package org.flight.backend.flight.dto;

import org.flight.backend.flight.model.FareFamily;

public record FareRulesResponse(
        int cabinBaggageKg,
        int checkedBaggageKg,
        int changeFee,
        boolean refundable,
        int cancellationFee,
        boolean standardSeatIncluded,
        boolean preferredSeatIncluded,
        boolean priorityServices,
        boolean loungeAccess,
        int milesEarnPercent
) {

    public static FareRulesResponse from(FareFamily family) {
        return new FareRulesResponse(family.getCabinBaggageKg(), family.getCheckedBaggageKg(), family.getChangeFee(),
                family.isRefundable(), Math.max(family.getCancellationFee(), 0), family.isStandardSeatIncluded(),
                family.isPreferredSeatIncluded(), family.isPriorityServices(), family.isLoungeAccess(),
                family.getMilesEarnPercent());
    }
}
