package org.flight.backend.service;

import org.flight.backend.model.CabinLayout;
import org.flight.backend.model.SeatDefinition;
import org.flight.backend.model.enums.AircraftType;
import org.flight.backend.model.enums.CabinClass;
import org.flight.backend.model.enums.SeatPosition;
import org.flight.backend.model.enums.SeatType;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Turns an aircraft's cabin layout (rows and seat letters) into the list of seats that can be sold.
 */
@Component
public class SeatCatalog {

    /** Every seat in one cabin of an aircraft, row by row. */
    public List<SeatDefinition> getSeats(AircraftType aircraft, CabinClass cabin) {
        CabinLayout layout = aircraft.layoutFor(cabin);
        // e.g. [[A, B, C], [D, E, F]] for a 3-3 layout; each inner list is a block of seats between aisles
        List<List<Character>> seatGroups = layout.seatGroups();
        List<SeatDefinition> seats = new ArrayList<>();

        for (int row = layout.firstRow(); row <= layout.lastRow(); row++) {
            boolean exitRow = layout.exitRows().contains(row);
            SeatType seatType = getSeatType(cabin, layout, row, exitRow);

            for (int groupIndex = 0; groupIndex < seatGroups.size(); groupIndex++) {
                List<Character> group = seatGroups.get(groupIndex);
                for (int seatIndex = 0; seatIndex < group.size(); seatIndex++) {
                    char letter = group.get(seatIndex);
                    String seatNumber = row + String.valueOf(letter); // e.g. "14C"
                    SeatPosition position = getSeatPosition(seatGroups.size(), groupIndex, group.size(), seatIndex);
                    seats.add(new SeatDefinition(seatNumber, row, letter, seatType, position, exitRow));
                }
            }
        }
        return seats;
    }

    /** Looks up one seat by its number, e.g. "14C". */
    public Optional<SeatDefinition> findSeat(AircraftType aircraft, CabinClass cabin, String seatNumber) {
        for (SeatDefinition seat : getSeats(aircraft, cabin)) {
            if (seat.seatNumber().equalsIgnoreCase(seatNumber)) {
                return Optional.of(seat);
            }
        }
        return Optional.empty();
    }

    private SeatType getSeatType(CabinClass cabin, CabinLayout layout, int row, boolean exitRow) {
        if (cabin == CabinClass.BUSINESS) {
            return SeatType.BUSINESS;
        }
        if (exitRow || layout.isBulkhead(row)) {
            return SeatType.EXTRA_LEGROOM; // exit rows and the first row have extra legroom
        }
        if (layout.preferredRows().contains(row)) {
            return SeatType.PREFERRED;
        }
        return SeatType.STANDARD;
    }

    /**
     * Window seats are on the outer edge of the first and last group; aisle seats are next to an aisle;
     * everything else is a middle seat.
     */
    private SeatPosition getSeatPosition(int numberOfGroups, int groupIndex, int groupSize, int seatIndex) {
        boolean isFirstGroup = groupIndex == 0;
        boolean isLastGroup = groupIndex == numberOfGroups - 1;
        boolean isFirstSeatInGroup = seatIndex == 0;
        boolean isLastSeatInGroup = seatIndex == groupSize - 1;

        if ((isFirstGroup && isFirstSeatInGroup) || (isLastGroup && isLastSeatInGroup)) {
            return SeatPosition.WINDOW;
        }
        if ((!isFirstGroup && isFirstSeatInGroup) || (!isLastGroup && isLastSeatInGroup)) {
            return SeatPosition.AISLE;
        }
        return SeatPosition.MIDDLE;
    }
}
