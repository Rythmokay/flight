package org.flight.backend.checkin.dto;

import org.flight.backend.booking.model.BookingStatus;

import java.util.List;

public record CheckInOverview(String pnr, BookingStatus bookingStatus, List<CheckInSegment> segments) {
}
