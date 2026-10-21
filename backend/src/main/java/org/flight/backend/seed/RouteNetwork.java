package org.flight.backend.seed;

import org.flight.backend.model.Airport;
import org.flight.backend.model.enums.AircraftType;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Builds the airline's daily timetable: which routes are flown, how often, at what times and with
 * which aircraft.
 * <p>
 * Every pair of Indian airports gets non-stop flights (more flights between big cities), and Indian
 * airports also get international flights. Each outbound flight gets an odd flight number (e.g. 101)
 * and its return flight the next even number (e.g. 102).
 * <p>
 * Usage: {@code new RouteNetwork(airportsByCode).buildTimetable()}
 */
class RouteNetwork {

    /** Big cities: 3 daily flights between two of them (5 between Delhi and Mumbai). */
    private static final List<String> METRO_AIRPORTS = List.of("DEL", "BOM", "BLR", "MAA", "HYD", "CCU");
    /** Smaller cities: 2 daily flights to a big city, 1 daily flight to another small city. */
    private static final List<String> REGIONAL_AIRPORTS = List.of("GOI", "COK", "AMD", "PNQ", "JAI", "LKO");

    /** The terminal each airport uses for this airline. */
    private static final Map<String, String> TERMINALS = Map.ofEntries(
            Map.entry("DEL", "3"), Map.entry("BOM", "2"), Map.entry("BLR", "2"), Map.entry("MAA", "1"),
            Map.entry("HYD", "1"), Map.entry("CCU", "1"), Map.entry("GOI", "1"), Map.entry("COK", "1"),
            Map.entry("AMD", "2"), Map.entry("PNQ", "1"), Map.entry("JAI", "2"), Map.entry("LKO", "3"),
            Map.entry("DXB", "1"), Map.entry("DOH", "1"), Map.entry("SIN", "3"), Map.entry("BKK", "1"),
            Map.entry("LHR", "4"));

    /** Departure times used for short and medium flights. */
    private static final List<LocalTime> DAYTIME_DEPARTURES = toTimes("06:00", "07:35", "09:10", "11:20", "13:45",
            "15:30", "17:15", "19:05", "20:50");
    /** Long flights leave late at night or early in the morning, like real long-haul schedules. */
    private static final List<LocalTime> LONG_HAUL_DEPARTURES = toTimes("01:55", "02:40", "09:50", "13:10", "23:15", "23:55");

    /** Flights longer than this (in miles) use the long-haul departure times. */
    private static final int LONG_HAUL_MILES = 2_000;

    private final Map<String, Airport> airportsByCode;
    private final List<RouteTemplate> timetable = new ArrayList<>();
    private int nextFlightNumber = 101;

    RouteNetwork(Map<String, Airport> airportsByCode) {
        this.airportsByCode = airportsByCode;
    }

    /** Creates the full list of daily flights. */
    List<RouteTemplate> buildTimetable() {
        addDomesticRoutes();
        addInternationalRoutes();
        timetable.sort((first, second) -> Integer.compare(first.flightNumber(), second.flightNumber()));
        return timetable;
    }

    /** Connects every pair of Indian airports. */
    private void addDomesticRoutes() {
        List<String> indianAirports = new ArrayList<>(METRO_AIRPORTS);
        indianAirports.addAll(REGIONAL_AIRPORTS);

        // Visit each pair of airports once: (DEL, BOM), (DEL, BLR), ... (JAI, LKO).
        for (int first = 0; first < indianAirports.size(); first++) {
            for (int second = first + 1; second < indianAirports.size(); second++) {
                String from = indianAirports.get(first);
                String to = indianAirports.get(second);
                addRoute(from, to, dailyFlightsBetween(from, to));
            }
        }
    }

    /** International flights. The order of this list never changes, so flight numbers stay the same. */
    private void addInternationalRoutes() {
        for (String airport : METRO_AIRPORTS) {
            addRoute(airport, "DXB", 2);   // Dubai
        }
        for (String airport : REGIONAL_AIRPORTS) {
            addRoute(airport, "DXB", 1);
        }
        for (String airport : List.of("DEL", "BOM", "BLR", "MAA", "HYD", "CCU", "COK", "AMD")) {
            addRoute(airport, "DOH", 1);   // Doha
        }
        for (String airport : List.of("DEL", "BOM", "BLR", "MAA", "HYD", "CCU", "COK")) {
            addRoute(airport, "SIN", 1);   // Singapore
        }
        for (String airport : List.of("DEL", "BOM", "BLR", "CCU")) {
            addRoute(airport, "BKK", 1);   // Bangkok
        }
        for (String airport : List.of("DEL", "BOM", "BLR")) {
            addRoute(airport, "LHR", 1);   // London
        }
    }

    private int dailyFlightsBetween(String from, String to) {
        boolean fromMetro = METRO_AIRPORTS.contains(from);
        boolean toMetro = METRO_AIRPORTS.contains(to);
        boolean delhiMumbai = (from.equals("DEL") && to.equals("BOM")) || (from.equals("BOM") && to.equals("DEL"));

        if (delhiMumbai) {
            return 5; // the busiest route
        }
        if (fromMetro && toMetro) {
            return 3;
        }
        if (fromMetro || toMetro) {
            return 2;
        }
        return 1;
    }

    /** Adds a route flown `dailyFlights` times a day in each direction. */
    private void addRoute(String fromCode, String toCode, int dailyFlights) {
        Airport from = airportsByCode.get(fromCode);
        Airport to = airportsByCode.get(toCode);
        int distanceMiles = from.distanceMilesTo(to);
        AircraftType aircraft = chooseAircraft(distanceMiles, nextFlightNumber);
        List<LocalTime> departureTimes = distanceMiles > LONG_HAUL_MILES ? LONG_HAUL_DEPARTURES : DAYTIME_DEPARTURES;

        // Spread a route's flights across the day. The starting slot depends on the airport pair,
        // so not every route leaves at the same time.
        int startSlot = Math.abs(Objects.hash(fromCode, toCode));
        int slotStep = departureTimes.size() / dailyFlights + 1;

        for (int flight = 0; flight < dailyFlights; flight++) {
            int outboundSlot = (startSlot + flight * slotStep) % departureTimes.size();
            int returnSlot = (startSlot + 3 + flight * slotStep) % departureTimes.size();
            LocalTime outboundTime = departureTimes.get(outboundSlot);
            LocalTime returnTime = departureTimes.get(returnSlot).plusMinutes(10);

            timetable.add(newRoute(nextFlightNumber, fromCode, toCode, outboundTime, aircraft));
            timetable.add(newRoute(nextFlightNumber + 1, toCode, fromCode, returnTime, aircraft));
            nextFlightNumber += 2;
        }
    }

    /** Bigger aircraft for longer flights. */
    private static AircraftType chooseAircraft(int distanceMiles, int flightNumber) {
        if (distanceMiles > 2_500) {
            return AircraftType.B787_9;
        }
        if (distanceMiles > 1_000) {
            return AircraftType.A321NEO;
        }
        if (distanceMiles > 600) {
            // Mix the two mid-size aircraft types.
            return flightNumber % 4 == 1 ? AircraftType.A321NEO : AircraftType.B737_MAX8;
        }
        return AircraftType.A320NEO;
    }

    private static RouteTemplate newRoute(int flightNumber, String from, String to, LocalTime departure, AircraftType aircraft) {
        return new RouteTemplate(flightNumber, from, to, departure, aircraft, TERMINALS.get(from), TERMINALS.get(to));
    }

    private static List<LocalTime> toTimes(String... times) {
        List<LocalTime> result = new ArrayList<>();
        for (String time : times) {
            result.add(LocalTime.parse(time));
        }
        return result;
    }
}
