package org.flight.backend.seed;

import org.flight.backend.model.enums.FareFamily;

/**
 * One flight of a demo booking, for example {@code new DemoLeg("DEL", "BOM", 1, 2, FareFamily.ECONOMY_CLASSIC)}
 * means "tomorrow's 3rd Delhi to Mumbai flight, in Economy Classic".
 *
 * @param daysFromToday  0 is today, 1 is tomorrow, -5 is five days ago
 * @param flightOfTheDay which of that day's flights on the route: 0 is the first, 1 the second, ...
 */
record DemoLeg(String origin, String destination, int daysFromToday, int flightOfTheDay, FareFamily fareFamily) {
}
