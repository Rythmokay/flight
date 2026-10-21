package org.flight.backend.seed;

import org.flight.backend.flight.model.FareFamily;

/**
 * One flight of a demo booking.
 *
 * @param dayOffset days from today (negative for past flights)
 * @param service   which of the day's services on the route to use (wraps around)
 */
record DemoLeg(String origin, String destination, int dayOffset, int service, FareFamily fareFamily) {
}
