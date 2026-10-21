package org.flight.backend.seat;

import org.flight.backend.flight.model.AircraftType;
import org.flight.backend.flight.model.CabinClass;
import org.flight.backend.flight.model.CabinLayout;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Expands an aircraft cabin layout into the individual seats offered for sale.
 */
@Component
public class SeatCatalog {

    public List<SeatDefinition> seatsFor(AircraftType aircraft, CabinClass cabin) {
        CabinLayout layout = aircraft.layoutFor(cabin);
        List<List<Character>> groups = layout.seatGroups();
        List<SeatDefinition> seats = new ArrayList<>();

        for (int row = layout.firstRow(); row <= layout.lastRow(); row++) {
            boolean exitRow = layout.exitRows().contains(row);
            SeatType type = typeFor(cabin, layout, row, exitRow);
            for (int g = 0; g < groups.size(); g++) {
                List<Character> group = groups.get(g);
                for (int i = 0; i < group.size(); i++) {
                    char letter = group.get(i);
                    seats.add(new SeatDefinition(row + String.valueOf(letter), row, letter, type,
                            positionOf(groups.size(), g, group.size(), i), exitRow));
                }
            }
        }
        return seats;
    }

    public Optional<SeatDefinition> find(AircraftType aircraft, CabinClass cabin, String seatNumber) {
        return seatsFor(aircraft, cabin).stream()
                .filter(seat -> seat.seatNumber().equalsIgnoreCase(seatNumber))
                .findFirst();
    }

    private SeatType typeFor(CabinClass cabin, CabinLayout layout, int row, boolean exitRow) {
        if (cabin == CabinClass.BUSINESS) {
            return SeatType.BUSINESS;
        }
        if (exitRow || layout.isBulkhead(row)) {
            return SeatType.EXTRA_LEGROOM;
        }
        if (layout.preferredRows().contains(row)) {
            return SeatType.PREFERRED;
        }
        return SeatType.STANDARD;
    }

    private SeatPosition positionOf(int groupCount, int groupIndex, int groupSize, int indexInGroup) {
        boolean firstGroup = groupIndex == 0;
        boolean lastGroup = groupIndex == groupCount - 1;
        if ((firstGroup && indexInGroup == 0) || (lastGroup && indexInGroup == groupSize - 1)) {
            return SeatPosition.WINDOW;
        }
        boolean touchesAisle = (!firstGroup && indexInGroup == 0) || (!lastGroup && indexInGroup == groupSize - 1);
        return touchesAisle ? SeatPosition.AISLE : SeatPosition.MIDDLE;
    }
}
