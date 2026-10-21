package org.flight.backend.flight;

import org.flight.backend.airport.Airport;
import org.flight.backend.airport.AirportService;
import org.flight.backend.airport.dto.AirportResponse;
import org.flight.backend.common.exception.BusinessRuleException;
import org.flight.backend.common.model.PassengerType;
import org.flight.backend.config.AppProperties;
import org.flight.backend.flight.dto.*;
import org.flight.backend.flight.model.CabinClass;
import org.flight.backend.flight.model.Flight;
import org.flight.backend.flight.model.FlightFare;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class FlightSearchService {

    /** Online sales close this long before scheduled departure. */
    public static final Duration SALES_CUTOFF = Duration.ofHours(3);

    private final FlightRepository flightRepository;
    private final AirportService airportService;
    private final FarePricingService pricingService;
    private final FlightMapper flightMapper;
    private final AppProperties properties;

    public FlightSearchService(FlightRepository flightRepository, AirportService airportService,
                               FarePricingService pricingService, FlightMapper flightMapper,
                               AppProperties properties) {
        this.flightRepository = flightRepository;
        this.airportService = airportService;
        this.pricingService = pricingService;
        this.flightMapper = flightMapper;
        this.properties = properties;
    }

    public FlightSearchResponse search(FlightSearchRequest request) {
        PassengerMix passengers = request.passengers();
        validate(request, passengers);

        Airport origin = airportService.getByCode(request.origin());
        Airport destination = airportService.getByCode(request.destination());
        CabinClass cabin = request.cabinOrDefault();

        List<FlightOptionResponse> outbound = findOptions(origin, destination, request.departureDate(), passengers, cabin);
        List<FlightOptionResponse> inbound = request.returnDate() == null ? List.of()
                : findOptions(destination, origin, request.returnDate(), passengers, cabin);

        return new FlightSearchResponse(AirportResponse.from(origin), AirportResponse.from(destination),
                request.departureDate(), request.returnDate(), passengers, cabin,
                properties.airline().currency(), outbound, inbound);
    }

    /**
     * Lowest available adult fare (including taxes) for each day in a window, used by the date ribbon.
     */
    public List<LowFareDay> lowFareCalendar(String originCode, String destinationCode, LocalDate centre,
                                            CabinClass cabin, int daysEitherSide) {
        LocalDate from = centre.minusDays(daysEitherSide);
        LocalDate to = centre.plusDays(daysEitherSide);
        Map<LocalDate, BigDecimal> lowest = new TreeMap<>();
        flightRepository.findBookableBetween(originCode.toUpperCase(Locale.ROOT), destinationCode.toUpperCase(Locale.ROOT),
                        from, to, Instant.now().plus(SALES_CUTOFF))
                .forEach(flight -> cheapestAdultFare(flight, cabin, 1).ifPresent(price ->
                        lowest.merge(flight.getDepartureDate(), price, BigDecimal::min)));

        List<LowFareDay> days = new ArrayList<>();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            days.add(new LowFareDay(day, lowest.get(day)));
        }
        return days;
    }

    private List<FlightOptionResponse> findOptions(Airport origin, Airport destination, LocalDate date,
                                                   PassengerMix passengers, CabinClass cabin) {
        Instant bookableAfter = Instant.now().plus(SALES_CUTOFF);
        return flightRepository.findBookable(origin.getIataCode(), destination.getIataCode(), date, bookableAfter)
                .stream()
                .map(flight -> toOption(flight, passengers, cabin))
                .toList();
    }

    private FlightOptionResponse toOption(Flight flight, PassengerMix passengers, CabinClass cabin) {
        List<FareOptionResponse> fares = flight.getFares().stream()
                .filter(fare -> fare.getFareFamily().getCabin() == cabin)
                .sorted(Comparator.comparing(fare -> fare.getFareFamily().ordinal()))
                .map(fare -> toFareOption(fare, passengers))
                .toList();

        BigDecimal lowest = fares.stream()
                .filter(FareOptionResponse::available)
                .map(FareOptionResponse::adultFare)
                .min(Comparator.naturalOrder())
                .orElse(null);

        return new FlightOptionResponse(flightMapper.toSummary(flight), lowest, fares);
    }

    public FareOptionResponse toFareOption(FlightFare fare, PassengerMix passengers) {
        List<PriceBreakdown> breakdown = Arrays.stream(PassengerType.values())
                .filter(type -> passengers.count(type) > 0)
                .map(type -> pricingService.price(fare, type))
                .toList();

        BigDecimal total = breakdown.stream()
                .map(line -> line.total().multiply(BigDecimal.valueOf(passengers.count(line.passengerType()))))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal adultFare = breakdown.stream()
                .filter(line -> line.passengerType() == PassengerType.ADT)
                .map(PriceBreakdown::total)
                .findFirst()
                .orElse(BigDecimal.ZERO);

        long milesEarned = Math.round(fare.getFlight().getDistanceMiles()
                * fare.getFareFamily().getMilesEarnPercent() / 100.0);

        return new FareOptionResponse(
                fare.getId(),
                fare.getFareFamily(),
                fare.getFareFamily().getDisplayName(),
                fare.getFareFamily().getCabin(),
                fare.getFareFamily().getBookingClass(),
                adultFare,
                total,
                fare.getSeatsAvailable(),
                fare.getSeatsAvailable() >= passengers.seatedPassengers(),
                milesEarned,
                breakdown,
                FareRulesResponse.from(fare.getFareFamily()));
    }

    private Optional<BigDecimal> cheapestAdultFare(Flight flight, CabinClass cabin, int seats) {
        return flight.getFares().stream()
                .filter(fare -> fare.getFareFamily().getCabin() == cabin && fare.getSeatsAvailable() >= seats)
                .map(fare -> pricingService.price(fare, PassengerType.ADT).total())
                .min(Comparator.naturalOrder());
    }

    private void validate(FlightSearchRequest request, PassengerMix passengers) {
        if (request.origin().equalsIgnoreCase(request.destination())) {
            throw new BusinessRuleException("SAME_CITY", "Departure and arrival airports must be different");
        }
        LocalDate today = LocalDate.now();
        if (request.departureDate().isBefore(today)) {
            throw new BusinessRuleException("DATE_IN_PAST", "Departure date cannot be in the past");
        }
        if (request.departureDate().isAfter(today.plusDays(properties.schedule().daysAhead()))) {
            throw new BusinessRuleException("SCHEDULE_NOT_OPEN",
                    "Our schedule is open for sale up to " + properties.schedule().daysAhead() + " days ahead");
        }
        if (request.returnDate() != null && request.returnDate().isBefore(request.departureDate())) {
            throw new BusinessRuleException("RETURN_BEFORE_DEPARTURE", "Return date must be on or after the departure date");
        }
        if (passengers.seatedPassengers() > properties.booking().maxPassengers()) {
            throw new BusinessRuleException("TOO_MANY_PASSENGERS",
                    "A maximum of " + properties.booking().maxPassengers() + " passengers (excluding infants) can be booked together");
        }
        if (passengers.infants() > passengers.adults()) {
            throw new BusinessRuleException("INFANT_RATIO", "Each infant must travel on the lap of an accompanying adult");
        }
    }
}
