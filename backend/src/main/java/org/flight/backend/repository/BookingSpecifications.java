package org.flight.backend.repository;

import org.flight.backend.model.Booking;
import org.flight.backend.model.enums.BookingStatus;

import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

/**
 * Reusable filters for searching bookings with the JPA Criteria API.
 * Each filter is only added to the query when the user actually supplied a value,
 * so no "parameter is null" checks end up in the SQL.
 */
public final class BookingSpecifications {

    private BookingSpecifications() {
    }

    /** Bookings in the given status. */
    public static Specification<Booking> hasStatus(BookingStatus status) {
        return (booking, query, criteriaBuilder) -> criteriaBuilder.equal(booking.get("status"), status);
    }

    /** Bookings whose reference equals the term, or whose contact email contains it. */
    public static Specification<Booking> matchesReferenceOrEmail(String term) {
        String reference = term.trim().toUpperCase(Locale.ROOT);
        String emailPattern = "%" + term.trim().toLowerCase(Locale.ROOT) + "%";
        return (booking, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.equal(booking.get("pnr"), reference),
                criteriaBuilder.like(criteriaBuilder.lower(booking.get("contactEmail")), emailPattern));
    }
}
