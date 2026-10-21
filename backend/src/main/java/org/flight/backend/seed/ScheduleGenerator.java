package org.flight.backend.seed;

import org.flight.backend.airport.Airport;
import org.flight.backend.airport.AirportRepository;
import org.flight.backend.common.util.Money;
import org.flight.backend.config.AppProperties;
import org.flight.backend.flight.FlightRepository;
import org.flight.backend.flight.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Publishes dated flights from the timetable so the schedule is always open for sale for the
 * configured number of days ahead. Fares and opening load factors are derived deterministically
 * from the flight and date, so regenerating a day produces the same result.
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

    @Scheduled(cron = "0 5 0 * * *")
    public void extendSchedule() {
        Map<String, Airport> airports = airportRepository.findAll().stream()
                .collect(Collectors.toMap(Airport::getIataCode, Function.identity()));
        List<RouteTemplate> timetable = RouteNetwork.timetable(airports);
        LocalDate today = LocalDate.now();

        int published = 0;
        for (int offset = -properties.schedule().daysBehind(); offset <= properties.schedule().daysAhead(); offset++) {
            LocalDate date = today.plusDays(offset);
            if (flightRepository.existsByDepartureDate(date)) {
                continue;
            }
            transactionTemplate.executeWithoutResult(status -> flightRepository.saveAll(
                    timetable.stream().map(route -> buildFlight(route, date, airports)).toList()));
            published++;
        }
        if (published > 0) {
            log.info("Published schedule for {} day(s), {} services per day", published, timetable.size());
        }
    }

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

        long daysOut = ChronoUnit.DAYS.between(LocalDate.now(), date);
        BigDecimal saverBase = economyBaseFare(distance, flight.isInternational(), route.departure(), date, daysOut, random);
        double loadFactor = daysOut < 0
                ? 0.78 + random.nextDouble() * 0.14
                : Math.min(0.9, 0.2 + random.nextDouble() * 0.3 + (daysOut < 7 ? 0.22 : daysOut < 14 ? 0.1 : 0));

        addCabinFares(flight, CabinClass.ECONOMY, saverBase, loadFactor,
                new double[]{0.25, 0.40, 0.35}, FareFamily.ECONOMY_SAVER, FareFamily.ECONOMY_CLASSIC, FareFamily.ECONOMY_FLEX);
        addCabinFares(flight, CabinClass.BUSINESS, saverBase, loadFactor * 0.8,
                new double[]{0.6, 0.4}, FareFamily.BUSINESS_CLASSIC, FareFamily.BUSINESS_FLEX);
        return flight;
    }

    private void addCabinFares(Flight flight, CabinClass cabin, BigDecimal saverBase, double loadFactor,
                               double[] bucketShare, FareFamily... families) {
        int capacity = flight.getAircraftType().layoutFor(cabin).capacity();
        int unsold = (int) Math.round(capacity * (1 - loadFactor));
        int allocated = 0;
        for (int i = 0; i < families.length; i++) {
            int seats = i == families.length - 1 ? unsold - allocated : (int) Math.floor(unsold * bucketShare[i]);
            allocated += seats;
            BigDecimal base = Money.round(saverBase.multiply(BigDecimal.valueOf(families[i].getPriceMultiplier())));
            flight.addFare(new FlightFare(families[i], base, Math.max(seats, 0)));
        }
    }

    private BigDecimal economyBaseFare(int distance, boolean international, LocalTime departure, LocalDate date,
                                       long daysOut, Random random) {
        double fare = international ? 4_000 + distance * 4.2 : 1_800 + distance * 3.6;
        int hour = departure.getHour();
        if ((hour >= 6 && hour < 9) || (hour >= 17 && hour < 21)) {
            fare *= 1.08;
        }
        DayOfWeek day = date.getDayOfWeek();
        if (day == DayOfWeek.FRIDAY || day == DayOfWeek.SUNDAY) {
            fare *= 1.10;
        }
        if (daysOut < 0) {
            fare *= 1.15;
        } else if (daysOut < 7) {
            fare *= 1.35;
        } else if (daysOut < 14) {
            fare *= 1.18;
        } else if (daysOut < 30) {
            fare *= 1.05;
        }
        fare *= 0.88 + random.nextDouble() * 0.24;
        return Money.round(BigDecimal.valueOf(fare));
    }

    /** Gate-to-gate time: taxi allowance plus cruise at roughly 460 mph, rounded to 5 minutes. */
    private static int blockTimeMinutes(int distanceMiles) {
        int minutes = 35 + (int) Math.round(distanceMiles / 7.7);
        return (int) (Math.round(minutes / 5.0) * 5);
    }

    private static String gateFor(Airport origin, Random random) {
        if (!origin.getCountryCode().equals("IN")) {
            return String.valueOf((char) ('A' + random.nextInt(4))) + (1 + random.nextInt(30));
        }
        return String.valueOf(1 + random.nextInt(48));
    }

    private static String randomLetters(Random random, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append((char) ('A' + random.nextInt(26)));
        }
        return sb.toString();
    }
}
