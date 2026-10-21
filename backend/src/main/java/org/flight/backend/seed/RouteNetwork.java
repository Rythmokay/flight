package org.flight.backend.seed;

import org.flight.backend.airport.Airport;
import org.flight.backend.flight.model.AircraftType;

import java.time.LocalTime;
import java.util.*;

/**
 * Builds the airline's daily timetable. Every pair of domestic stations is served non-stop
 * (more frequencies between metros), and each domestic station has international service
 * sized to its catchment. Each outbound service gets an odd flight number and its return
 * the following even number.
 */
final class RouteNetwork {

    private static final List<String> METROS = List.of("DEL", "BOM", "BLR", "MAA", "HYD", "CCU");
    private static final List<String> REGIONAL = List.of("GOI", "COK", "AMD", "PNQ", "JAI", "LKO");

    /** International frequencies per day from each domestic station. */
    private static final Map<String, Map<String, Integer>> INTERNATIONAL = Map.of(
            "DXB", frequencies(METROS, 2, REGIONAL, 1),
            "DOH", frequencies(METROS, 1, List.of("COK", "AMD"), 1),
            "SIN", frequencies(METROS, 1, List.of("COK"), 1),
            "BKK", frequencies(List.of("DEL", "BOM", "BLR", "CCU"), 1, List.of(), 0),
            "LHR", frequencies(List.of("DEL", "BOM", "BLR"), 1, List.of(), 0));

    private static final Map<String, String> TERMINALS = Map.ofEntries(
            Map.entry("DEL", "3"), Map.entry("BOM", "2"), Map.entry("BLR", "2"), Map.entry("MAA", "1"),
            Map.entry("HYD", "1"), Map.entry("CCU", "1"), Map.entry("GOI", "1"), Map.entry("COK", "1"),
            Map.entry("AMD", "2"), Map.entry("PNQ", "1"), Map.entry("JAI", "2"), Map.entry("LKO", "3"),
            Map.entry("DXB", "1"), Map.entry("DOH", "1"), Map.entry("SIN", "3"), Map.entry("BKK", "1"),
            Map.entry("LHR", "4"));

    /** Departure banks for short and medium haul flying. */
    private static final List<LocalTime> DAY_BANKS = times("06:00", "07:35", "09:10", "11:20", "13:45",
            "15:30", "17:15", "19:05", "20:50");
    /** Long-haul departures leave late at night or early morning to fit slot times at the far end. */
    private static final List<LocalTime> NIGHT_BANKS = times("01:55", "02:40", "09:50", "13:10", "23:15", "23:55");

    private RouteNetwork() {
    }

    static List<RouteTemplate> timetable(Map<String, Airport> airports) {
        List<RouteTemplate> routes = new ArrayList<>();
        int[] number = {101};

        List<String> domestic = new ArrayList<>(METROS);
        domestic.addAll(REGIONAL);
        for (int i = 0; i < domestic.size(); i++) {
            for (int j = i + 1; j < domestic.size(); j++) {
                String a = domestic.get(i);
                String b = domestic.get(j);
                int daily = METROS.contains(a) && METROS.contains(b) ? 3 : METROS.contains(a) || METROS.contains(b) ? 2 : 1;
                if (Set.of(a, b).equals(Set.of("DEL", "BOM"))) {
                    daily = 5;
                }
                addPair(routes, number, airports.get(a), airports.get(b), daily);
            }
        }

        INTERNATIONAL.forEach((foreign, origins) -> origins.forEach((origin, daily) ->
                addPair(routes, number, airports.get(origin), airports.get(foreign), daily)));

        routes.sort(Comparator.comparingInt(RouteTemplate::flightNumber));
        return routes;
    }

    private static void addPair(List<RouteTemplate> routes, int[] number, Airport from, Airport to, int daily) {
        int distance = from.distanceMilesTo(to);
        AircraftType aircraft = aircraftFor(distance, number[0]);
        List<LocalTime> banks = distance > 2_000 ? NIGHT_BANKS : DAY_BANKS;
        int seed = Math.abs(Objects.hash(from.getIataCode(), to.getIataCode()));

        for (int i = 0; i < daily; i++) {
            LocalTime out = banks.get((seed + i * (banks.size() / daily + 1)) % banks.size());
            LocalTime back = banks.get((seed + 3 + i * (banks.size() / daily + 1)) % banks.size());
            routes.add(route(number[0], from, to, out, aircraft));
            routes.add(route(number[0] + 1, to, from, back.plusMinutes(10), aircraft));
            number[0] += 2;
        }
    }

    private static AircraftType aircraftFor(int distanceMiles, int flightNumber) {
        if (distanceMiles > 2_500) {
            return AircraftType.B787_9;
        }
        if (distanceMiles > 1_000) {
            return AircraftType.A321NEO;
        }
        if (distanceMiles > 600) {
            return flightNumber % 4 == 1 ? AircraftType.A321NEO : AircraftType.B737_MAX8;
        }
        return AircraftType.A320NEO;
    }

    private static RouteTemplate route(int number, Airport from, Airport to, LocalTime time, AircraftType aircraft) {
        return new RouteTemplate(number, from.getIataCode(), to.getIataCode(), time, aircraft,
                TERMINALS.get(from.getIataCode()), TERMINALS.get(to.getIataCode()));
    }

    private static Map<String, Integer> frequencies(List<String> primary, int primaryDaily,
                                                    List<String> secondary, int secondaryDaily) {
        Map<String, Integer> map = new LinkedHashMap<>();
        primary.forEach(code -> map.put(code, primaryDaily));
        secondary.forEach(code -> map.put(code, secondaryDaily));
        return map;
    }

    private static List<LocalTime> times(String... values) {
        return Arrays.stream(values).map(LocalTime::parse).toList();
    }
}
