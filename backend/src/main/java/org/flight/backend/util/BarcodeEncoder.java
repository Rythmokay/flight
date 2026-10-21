package org.flight.backend.util;

import org.flight.backend.model.BookingSegment;
import org.flight.backend.model.Flight;
import org.flight.backend.model.Passenger;
import org.flight.backend.model.TicketCoupon;

import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Builds the mandatory items of an IATA BCBP (Resolution 792) single-leg barcode string.
 */
@Component
public class BarcodeEncoder {

    public String encode(Passenger passenger, BookingSegment segment, TicketCoupon coupon) {
        Flight flight = segment.getFlight();
        String name = (passenger.getLastName() + "/" + passenger.getFirstName() + " " + passenger.getTitle())
                .toUpperCase(Locale.ROOT);
        String carrier = flight.getFlightNumber().substring(0, 2);
        String number = flight.getFlightNumber().substring(2);

        return "M1"
                + pad(name, 20)
                + "E"
                + pad(passenger.getBooking().getPnr(), 7)
                + flight.getOrigin().getIataCode()
                + flight.getDestination().getIataCode()
                + pad(carrier, 3)
                + pad(leftZero(number, 4), 5)
                + leftZero(String.valueOf(flight.getDepartureDate().getDayOfYear()), 3)
                + segment.getBookingClass()
                + leftZero(coupon.getSeatNumber(), 4)
                + pad(leftZero(String.valueOf(coupon.getBoardingSequence()), 4), 5)
                + "1"
                + "00";
    }

    private static String pad(String value, int length) {
        String trimmed = value.length() > length ? value.substring(0, length) : value;
        return String.format("%-" + length + "s", trimmed); // pad with spaces on the right
    }

    private static String leftZero(String value, int length) {
        return "0".repeat(Math.max(0, length - value.length())) + value;
    }
}
