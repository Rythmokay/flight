package org.flight.backend.service;

import org.flight.backend.exception.ResourceNotFoundException;
import org.flight.backend.model.Booking;
import org.flight.backend.repository.BookingRepository;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * Resolves a booking by record locator and checks that the caller may access it: either the
 * signed-in member who made it, an administrator, or anyone who knows a passenger's last name
 * (the standard "manage booking" credential pair).
 */
@Service
public class BookingAccessService {

    private final BookingRepository bookingRepository;

    public BookingAccessService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    public Booking findBooking(String pnr, Jwt jwt, String lastName) {
        String locator = pnr == null ? "" : pnr.trim().toUpperCase(Locale.ROOT);
        Booking booking = bookingRepository.findByPnr(locator)
                .orElseThrow(BookingAccessService::notFound);

        if (isOwnerOrAdmin(booking, jwt) || matchesLastName(booking, lastName)) {
            return booking;
        }
        // Do not reveal whether the PNR exists when the credentials do not match.
        throw notFound();
    }

    private boolean isOwnerOrAdmin(Booking booking, Jwt jwt) {
        if (jwt == null) {
            return false;
        }
        List<String> roles = jwt.getClaimAsStringList("roles");
        if (roles != null && roles.contains("ADMIN")) {
            return true;
        }
        return booking.getUser() != null && booking.getUser().getId().toString().equals(jwt.getSubject());
    }

    private boolean matchesLastName(Booking booking, String lastName) {
        if (lastName == null || lastName.isBlank()) {
            return false;
        }
        String normalised = lastName.trim().toLowerCase(Locale.ROOT);
        return booking.getPassengers().stream()
                .anyMatch(passenger -> passenger.getLastName().toLowerCase(Locale.ROOT).equals(normalised));
    }

    private static ResourceNotFoundException notFound() {
        return new ResourceNotFoundException(
                "We couldn't find a booking matching that reference and last name. Please check and try again.");
    }
}
