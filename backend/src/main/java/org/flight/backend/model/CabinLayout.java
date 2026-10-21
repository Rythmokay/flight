package org.flight.backend.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Describes the seating plan of a single cabin.
 *
 * @param firstRow       first row number of the cabin
 * @param lastRow        last row number of the cabin
 * @param layout         seat letters grouped by aisle, e.g. "ABC-DEF" for a 3-3 configuration
 * @param exitRows       over-wing exit rows (extra legroom, restricted to eligible adults)
 * @param preferredRows  rows sold as preferred seats (closer to the front, quicker deplaning)
 */
public record CabinLayout(int firstRow, int lastRow, String layout, Set<Integer> exitRows, Set<Integer> preferredRows) {

    public List<List<Character>> seatGroups() {
        List<List<Character>> groups = new ArrayList<>();
        for (String group : layout.split("-")) {
            List<Character> letters = new ArrayList<>();
            for (char letter : group.toCharArray()) {
                letters.add(letter);
            }
            groups.add(letters);
        }
        return groups;
    }

    public int seatsPerRow() {
        return layout.replace("-", "").length();
    }

    public int capacity() {
        return (lastRow - firstRow + 1) * seatsPerRow();
    }

    public boolean isBulkhead(int row) {
        return row == firstRow;
    }
}
