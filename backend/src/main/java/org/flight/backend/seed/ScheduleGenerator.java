package org.flight.backend.seed;

import org.flight.backend.config.AppProperties;
import org.flight.backend.model.Airport;
import org.flight.backend.model.Flight;
import org.flight.backend.model.FlightFare;
import org.flight.backend.model.enums.CabinClass;
import org.flight.backend.model.enums.FareFamily;
import org.flight.backend.repository.AirportRepository;
import org.flight.backend.repository.FlightRepository;
import org.flight.backend.util.Money;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/**
 * Turns the daily timetable into real flights for each date, so customers can always book
 * 45 days ahead (and past flights exist for the demo bookings).
 * <p>
 * Prices and seats sold use a random number generator seeded with the flight number and date,
 * so the same flight on the same day always gets the same "random" values.
 */
@Component
public class ScheduleGenerator {

    private static final Logger log = LoggerFactory.getLogger(ScheduleGenerator.class);

    private final FlightRepository flightRepository;
    private final AirportRepository airportRepository;
    private final TransactionTemplate transactionTemplate;
    private final AppProperties properties;

    public ScheduleGenerator(FlightRepository flightRepository, AirportRepository airportRepository,
                             TransactionTemplate transactionTemplate, AppProperties properties) {
        this.flightRepository = flightRepository;
        this.airportRepository = airportRepository;
        this.transactionTemplate = transactionTemplate;
        this.properties = properties;
    }

    /** Runs when the app starts and again every night at 00:05, adding flights for any missing dates. */
    @Scheduled(cron = "0 5 0 * * *")
    public void extendSchedule() {
        Map<String, Airport> airports = new HashMap<>();
        for (Airport airport : airportRepository.findAll()) {
            airports.put(airport.getIataCode(), airport);
        }
        List<RouteTemplate> timetable = new RouteNetwork(airports).buildTimetable();

        LocalDate firstDate = LocalDate.now().minusDays(properties.schedule().daysBehind());
        LocalDate lastDate = LocalDate.now().plusDays(properties.schedule().daysAhead());
        int daysAdded = 0;

        for (LocalDate date = firstDate; !date.isAfter(lastDate); date = date.plusDays(1)) {
            if (flightRepository.existsByDepartureDate(date)) {
                continue; // this day was already created
            }
            List<Flight> flights = new ArrayList<>();
            for (RouteTemplate route : timetable) {
                flights.add(buildFlight(route, date, airports));
            }
            transactionTemplate.executeWithoutResult(status -> flightRepository.saveAll(flights));
            daysAdded++;
        }

        if (daysAdded > 0) {
            log.info("Published schedule for {} day(s), {} flights per day", daysAdded, timetable.size());
        }
    }

    /** Creates one flight, e.g. AX101 on 21 October, with its times, aircraft, gate and fares. */
    private Flight buildFlight(RouteTemplate route, LocalDate date, Map<String, Airport> airports) {
        Airport origin = airports.get(route.origin());
        Airport destination = airports.get(route.destination());
        String flightNumber = properties.airline().designator() + route.flightNumber();
        Random random = new Random(Objects.hash(flightNumber, date));

        int distance = origin.distanceMilesTo(destination);
        Instant departure = date.atTime(route.departure()).atZone(origin.zoneId()).toInstant();
        Instant arrival = departure.plus(blockTimeMinutes(distance), ChronoUnit.MINUTES);

        Flight flight = new Flight();
        flight.setFlightNumber(flightNumber);
        flight.setOrigin(origin);
        flight.setDestination(destination);
        flight.setDepartureDate(date);
        flight.setScheduledDeparture(departure);
        flight.setScheduledArrival(arrival);
        flight.setAircraftType(route.aircraft());
        flight.setAircraftRegistration("VT-" + randomLetters(random, 3));
        flight.setDepartureTerminal(route.departureTerminal());
        flight.setArrivalTerminal(route.arrivalTerminal());
        flight.setDepartureGate(gateFor(origin, random));
        flight.setDistanceMiles(distance);

        long daysUntilDeparture = ChronoUnit.DAYS.between(LocalDate.now(), date);
        BigDecimal saverPrice = calculateSaverPrice(distance, flight.isInternational(), route.departure(), date,
                daysUntilDeparture, random);
        double shareAlreadySold = chooseShareAlreadySold(daysUntilDeparture, random);

        // Economy: of the seats still for sale, 25% are sold as Saver, 40% as Classic and the rest as Flex.
        int economySeatsLeft = seatsLeftToSell(flight, CabinClass.ECONOMY, shareAlreadySold);
        int saverSeats = (int) Math.floor(economySeatsLeft * 0.25);
        int classicSeats = (int) Math.floor(economySeatsLeft * 0.40);
        int flexSeats = economySeatsLeft - saverSeats - classicSeats;
        addFare(flight, FareFamily.ECONOMY_SAVER, saverPrice, saverSeats);
        addFare(flight, FareFamily.ECONOMY_CLASSIC, saverPrice, classicSeats);
        addFare(flight, FareFamily.ECONOMY_FLEX, saverPrice, flexSeats);

        // Business sells a little slower than Economy: 60% Business Classic, the rest Business Flex.
        int businessSeatsLeft = seatsLeftToSell(flight, CabinClass.BUSINESS, shareAlreadySold * 0.8);
        int businessClassicSeats = (int) Math.floor(businessSeatsLeft * 0.6);
        int businessFlexSeats = businessSeatsLeft - businessClassicSeats;
        addFare(flight, FareFamily.BUSINESS_CLASSIC, saverPrice, businessClassicSeats);
        addFare(flight, FareFamily.BUSINESS_FLEX, saverPrice, businessFlexSeats);
        return flight;
    }

    /**
     * How full the flight already is, from 0.0 (empty) to 1.0 (full).
     * Past flights were 78-92% full; flights leaving soon are fuller than flights weeks away.
     */
    private double chooseShareAlreadySold(long daysUntilDeparture, Random random) {
        if (daysUntilDeparture < 0) {
            return 0.78 + random.nextDouble() * 0.14;
        }
        double shareSold = 0.2 + random.nextDouble() * 0.3;
        if (daysUntilDeparture < 7) {
            shareSold += 0.22;
        } else if (daysUntilDeparture < 14) {
            shareSold += 0.1;
        }
        return Math.min(0.9, shareSold);
    }

    private int seatsLeftToSell(Flight flight, CabinClass cabin, double shareAlreadySold) {
        int seatsInCabin = flight.getAircraftType().layoutFor(cabin).capacity();
        return (int) Math.round(seatsInCabin * (1 - shareAlreadySold));
    }

    /** Adds a fare to the flight. Its price is the Saver price times the fare's multiplier. */
    private void addFare(Flight flight, FareFamily fareFamily, BigDecimal saverPrice, int seats) {
        BigDecimal multiplier = BigDecimal.valueOf(fareFamily.getPriceMultiplier());
        BigDecimal baseFare = Money.round(saverPrice.multiply(multiplier));
        flight.addFare(new FlightFare(fareFamily, baseFare, Math.max(seats, 0)));
    }

    /** The cheapest Economy price, before taxes. Longer, busier and last-minute flights cost more. */
    private BigDecimal calculateSaverPrice(int distance, boolean international, LocalTime departure, LocalDate date,
                                           long daysUntilDeparture, Random random) {
        // A starting price plus a price per mile.
        double fare;
        if (international) {
            fare = 4_000 + distance * 4.2;
        } else {
            fare = 1_800 + distance * 3.6;
        }

        // Morning (06:00-09:00) and evening (17:00-21:00) flights are popular: +8%.
        int hour = departure.getHour();
        boolean isPeakTime = (hour >= 6 && hour < 9) || (hour >= 17 && hour < 21);
        if (isPeakTime) {
            fare *= 1.08;
        }

        // Fridays and Sundays are popular: +10%.
        DayOfWeek day = date.getDayOfWeek();
        if (day == DayOfWeek.FRIDAY || day == DayOfWeek.SUNDAY) {
            fare *= 1.10;
        }

        // The closer to departure, the more expensive.
        if (daysUntilDeparture < 0) {
            fare *= 1.15;
        } else if (daysUntilDeparture < 7) {
            fare *= 1.35;
        } else if (daysUntilDeparture < 14) {
            fare *= 1.18;
        } else if (daysUntilDeparture < 30) {
            fare *= 1.05;
        }

        // A random change between -12% and +12%, so flights don't all cost the same.
        fare *= 0.88 + random.nextDouble() * 0.24;
        return Money.round(BigDecimal.valueOf(fare));
    }

    /** Flight time: 35 minutes for taxiing, take-off and landing, plus flying at about 460 mph, rounded to 5 minutes. */
    private static int blockTimeMinutes(int distanceMiles) {
        int minutes = 35 + (int) Math.round(distanceMiles / 7.7);
        return (int) (Math.round(minutes / 5.0) * 5);
    }

    /** Indian airports use gate numbers (1-48); other airports use a letter and a number (B12). */
    private static String gateFor(Airport origin, Random random) {
        if (!origin.getCountryCode().equals("IN")) {
            return String.valueOf((char) ('A' + random.nextInt(4))) + (1 + random.nextInt(30));
        }
        return String.valueOf(1 + random.nextInt(48));
    }

    private static String randomLetters(Random random, int count) {
        StringBuilder letters = new StringBuilder();
        for (int letterNumber = 0; letterNumber < count; letterNumber++) {
            letters.append((char) ('A' + random.nextInt(26)));
        }
        return letters.toString();
    }
}
