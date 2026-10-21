package org.flight.backend.model.enums;

/**
 * The fares we sell. A "fare family" is a ticket type with its own price and rules:
 * how much baggage you get, what changing or cancelling costs, which seats are free, and so on.
 * <p>
 * Each fare is written in the same order:
 * <pre>
 *   cabin, name shown to customers, booking class letter,
 *   cabin bag kg, checked bag kg,
 *   change fee, cancellation fee (-1 means the ticket cannot be refunded),
 *   standard seat free?, preferred seat free?,
 *   priority check-in and boarding?, lounge access?,
 *   miles earned (% of the flight distance), price compared with Saver (1.00 = same price)
 * </pre>
 */
public enum FareFamily {

    ECONOMY_SAVER(
            CabinClass.ECONOMY, "Saver", "V",
            7, 15,
            3_000, -1,
            false, false,
            false, false,
            25, 1.00),

    ECONOMY_CLASSIC(
            CabinClass.ECONOMY, "Classic", "M",
            7, 25,
            1_500, 3_500,
            true, false,
            false, false,
            100, 1.28),

    ECONOMY_FLEX(
            CabinClass.ECONOMY, "Flex", "Y",
            7, 30,
            0, 0,
            true, true,
            true, false,
            150, 1.65),

    BUSINESS_CLASSIC(
            CabinClass.BUSINESS, "Business Classic", "C",
            14, 40,
            2_000, 5_000,
            true, true,
            true, true,
            200, 3.20),

    BUSINESS_FLEX(
            CabinClass.BUSINESS, "Business Flex", "J",
            14, 50,
            0, 0,
            true, true,
            true, true,
            250, 3.90);

    private final CabinClass cabin;
    private final String displayName;
    /** One-letter code airlines use for the fare (printed on the ticket and boarding pass). */
    private final String bookingClass;
    private final int cabinBaggageKg;
    private final int checkedBaggageKg;
    /** Fee in rupees to change the flight. */
    private final int changeFee;
    /** Fee in rupees, per passenger per flight, to cancel. -1 means the ticket cannot be refunded. */
    private final int cancellationFee;
    private final boolean standardSeatIncluded;
    private final boolean preferredSeatIncluded;
    private final boolean priorityServices;
    private final boolean loungeAccess;
    /** Loyalty miles earned, as a percentage of the miles flown. */
    private final int milesEarnPercent;
    /** How much more this fare costs than Saver on the same flight (1.28 = 28% more). */
    private final double priceMultiplier;

    FareFamily(CabinClass cabin, String displayName, String bookingClass,
               int cabinBaggageKg, int checkedBaggageKg,
               int changeFee, int cancellationFee,
               boolean standardSeatIncluded, boolean preferredSeatIncluded,
               boolean priorityServices, boolean loungeAccess,
               int milesEarnPercent, double priceMultiplier) {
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

    /** Saver tickets cannot be refunded; every other fare can (minus the cancellation fee). */
    public boolean isRefundable() {
        return cancellationFee >= 0;
    }

    public CabinClass getCabin() {
        return cabin;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBookingClass() {
        return bookingClass;
    }

    public int getCabinBaggageKg() {
        return cabinBaggageKg;
    }

    public int getCheckedBaggageKg() {
        return checkedBaggageKg;
    }

    public int getChangeFee() {
        return changeFee;
    }

    public int getCancellationFee() {
        return cancellationFee;
    }

    public boolean isStandardSeatIncluded() {
        return standardSeatIncluded;
    }

    public boolean isPreferredSeatIncluded() {
        return preferredSeatIncluded;
    }

    public boolean hasPriorityServices() {
        return priorityServices;
    }

    public boolean hasLoungeAccess() {
        return loungeAccess;
    }

    public int getMilesEarnPercent() {
        return milesEarnPercent;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }
}
