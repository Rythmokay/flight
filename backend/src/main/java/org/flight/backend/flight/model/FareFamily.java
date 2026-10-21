package org.flight.backend.flight.model;

/**
 * Branded fare families. Each family maps to a reservation booking designator (RBD)
 * and carries the fare rules that are shown to the customer before purchase.
 */
public enum FareFamily {

    ECONOMY_SAVER(CabinClass.ECONOMY, "Saver", "V", 7, 15, 3_000, -1, false, false, false, false, 25, 1.00),
    ECONOMY_CLASSIC(CabinClass.ECONOMY, "Classic", "M", 7, 25, 1_500, 3_500, true, false, false, false, 100, 1.28),
    ECONOMY_FLEX(CabinClass.ECONOMY, "Flex", "Y", 7, 30, 0, 0, true, true, true, false, 150, 1.65),
    BUSINESS_CLASSIC(CabinClass.BUSINESS, "Business Classic", "C", 14, 40, 2_000, 5_000, true, true, true, true, 200, 3.20),
    BUSINESS_FLEX(CabinClass.BUSINESS, "Business Flex", "J", 14, 50, 0, 0, true, true, true, true, 250, 3.90);

    private final CabinClass cabin;
    private final String displayName;
    private final String bookingClass;
    private final int cabinBaggageKg;
    private final int checkedBaggageKg;
    private final int changeFee;
    /** Cancellation fee per passenger per segment; -1 means the base fare is non-refundable. */
    private final int cancellationFee;
    private final boolean standardSeatIncluded;
    private final boolean preferredSeatIncluded;
    private final boolean priorityServices;
    private final boolean loungeAccess;
    private final int milesEarnPercent;
    private final double priceMultiplier;

    FareFamily(CabinClass cabin, String displayName, String bookingClass, int cabinBaggageKg, int checkedBaggageKg,
               int changeFee, int cancellationFee, boolean standardSeatIncluded, boolean preferredSeatIncluded,
               boolean priorityServices, boolean loungeAccess, int milesEarnPercent, double priceMultiplier) {
        this.cabin = cabin;
        this.displayName = displayName;
        this.bookingClass = bookingClass;
        this.cabinBaggageKg = cabinBaggageKg;
        this.checkedBaggageKg = checkedBaggageKg;
        this.changeFee = changeFee;
        this.cancellationFee = cancellationFee;
        this.standardSeatIncluded = standardSeatIncluded;
        this.preferredSeatIncluded = preferredSeatIncluded;
        this.priorityServices = priorityServices;
        this.loungeAccess = loungeAccess;
        this.milesEarnPercent = milesEarnPercent;
        this.priceMultiplier = priceMultiplier;
    }

    public boolean isRefundable() {
        return cancellationFee >= 0;
    }

    public CabinClass getCabin() { return cabin; }
    public String getDisplayName() { return displayName; }
    public String getBookingClass() { return bookingClass; }
    public int getCabinBaggageKg() { return cabinBaggageKg; }
    public int getCheckedBaggageKg() { return checkedBaggageKg; }
    public int getChangeFee() { return changeFee; }
    public int getCancellationFee() { return cancellationFee; }
    public boolean isStandardSeatIncluded() { return standardSeatIncluded; }
    public boolean isPreferredSeatIncluded() { return preferredSeatIncluded; }
    public boolean isPriorityServices() { return priorityServices; }
    public boolean isLoungeAccess() { return loungeAccess; }
    public int getMilesEarnPercent() { return milesEarnPercent; }
    public double getPriceMultiplier() { return priceMultiplier; }
}
