package org.flight.backend.config;

import org.flight.backend.model.Booking;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Strongly typed view of the {@code app.*} configuration tree.
 */
@ConfigurationProperties(prefix = "app")
public record AppProperties(
        Airline airline,
        Security security,
        Cors cors,
        Booking booking,
        CheckIn checkIn,
        Schedule schedule,
        Payments payments,
        KeepAlive keepAlive
) {

    public record Airline(String name, String designator, String ticketPrefix, String currency) {
    }

    public record Security(String jwtSecret, long tokenValidityMinutes) {
    }

    public record Cors(List<String> allowedOrigins) {
    }

    /**
     * @param holdExpiryCheck how often unpaid bookings past their hold time are cleaned up (e.g. PT1M = every minute)
     */
    public record Booking(int holdMinutes, int maxPassengers, String holdExpiryCheck) {
    }

    /**
     * @param url the app's own public address; when set, {@code KeepAliveJob} pings it every 5 minutes
     */
    public record KeepAlive(String url) {
    }

    public record CheckIn(int opensHoursBeforeDeparture, int closesMinutesBeforeDeparture) {
    }

    /**
     * @param provider which payment provider takes payments: sandbox (built-in simulator) or razorpay
     */
    public record Payments(String provider, Razorpay razorpay) {

        public boolean razorpayEnabled() {
            return "razorpay".equalsIgnoreCase(provider);
        }
    }

    public record Razorpay(String keyId, String keySecret) {
    }

    /**
     * @param daysAhead  how far ahead the schedule is open for sale
     * @param daysBehind how many past days of operated flights are kept (for trip history)
     */
    public record Schedule(int daysAhead, int daysBehind) {
    }
}
