package org.flight.backend.flight;

import jakarta.persistence.LockModeType;
import org.flight.backend.airport.Airport;
import org.flight.backend.flight.model.Flight;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    @EntityGraph(attributePaths = {"origin", "destination", "fares"})
    @Query("""
            select f from Flight f
            where f.origin.iataCode = :origin and f.destination.iataCode = :destination
              and f.departureDate = :date and f.scheduledDeparture > :bookableAfter
              and f.status <> org.flight.backend.flight.model.FlightStatus.CANCELLED
            order by f.scheduledDeparture
            """)
    List<Flight> findBookable(@Param("origin") String origin,
                              @Param("destination") String destination,
                              @Param("date") LocalDate date,
                              @Param("bookableAfter") Instant bookableAfter);

    @EntityGraph(attributePaths = {"origin", "destination", "fares"})
    @Query("""
            select f from Flight f
            where f.origin.iataCode = :origin and f.destination.iataCode = :destination
              and f.departureDate between :from and :to and f.scheduledDeparture > :bookableAfter
              and f.status <> org.flight.backend.flight.model.FlightStatus.CANCELLED
            """)
    List<Flight> findBookableBetween(@Param("origin") String origin,
                                     @Param("destination") String destination,
                                     @Param("from") LocalDate from,
                                     @Param("to") LocalDate to,
                                     @Param("bookableAfter") Instant bookableAfter);

    @EntityGraph(attributePaths = {"origin", "destination"})
    Optional<Flight> findByFlightNumberAndDepartureDate(String flightNumber, LocalDate departureDate);

    @EntityGraph(attributePaths = {"origin", "destination"})
    List<Flight> findByOriginIataCodeAndDestinationIataCodeAndDepartureDateOrderByScheduledDeparture(
            String origin, String destination, LocalDate departureDate);

    @EntityGraph(attributePaths = {"origin", "destination"})
    List<Flight> findByDepartureDateOrderByScheduledDeparture(LocalDate departureDate);

    @EntityGraph(attributePaths = {"origin", "destination"})
    @Query("select f from Flight f where f.id = :id")
    Optional<Flight> findWithAirportsById(@Param("id") Long id);

    boolean existsByDepartureDate(LocalDate departureDate);

    @Query("select distinct f.destination from Flight f where f.origin.iataCode = :origin and f.departureDate >= :from")
    List<Airport> findDestinationsServedFrom(@Param("origin") String origin, @Param("from") LocalDate from);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Flight f where f.id = :id")
    Optional<Flight> lockById(@Param("id") Long id);
}
