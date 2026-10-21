package org.flight.backend.dto.response;

import org.flight.backend.model.enums.BookingStatus;

import java.util.List;

public record CheckInOverview(String pnr, BookingStatus bookingStatus, List<CheckInSegment> segments) {
}
