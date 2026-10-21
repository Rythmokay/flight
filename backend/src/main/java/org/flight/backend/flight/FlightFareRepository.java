package org.flight.backend.flight;

import org.flight.backend.flight.model.FlightFare;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FlightFareRepository extends JpaRepository<FlightFare, Long> {

    @EntityGraph(attributePaths = {"flight", "flight.origin", "flight.destination"})
    @Query("select ff from FlightFare ff where ff.id = :id")
    Optional<FlightFare> findWithFlightById(@Param("id") Long id);
}
