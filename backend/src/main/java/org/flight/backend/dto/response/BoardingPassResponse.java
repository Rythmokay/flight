package org.flight.backend.dto.response;

import org.flight.backend.model.enums.CabinClass;

import java.time.LocalDateTime;

public record BoardingPassResponse(
        String pnr,
        String passengerName,
        String ticketNumber,
        String frequentFlyerNumber,
        FlightSummary flight,
        CabinClass cabin,
        String fareName,
        String seatNumber,
        int boardingGroup,
        int sequenceNumber,
        LocalDateTime boardingTimeLocal,
        LocalDateTime gateClosesLocal,
        boolean priority,
        boolean loungeAccess,
        String infantName,
        String specialServices,
        /** IATA Resolution 792 Bar Coded Boarding Pass (BCBP) payload. */
        String barcodeData
) {
}
