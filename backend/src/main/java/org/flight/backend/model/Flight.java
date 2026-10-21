package org.flight.backend.model;

import org.flight.backend.model.enums.AircraftType;
import org.flight.backend.model.enums.FlightStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A single dated operation of a scheduled flight, e.g. AX 101 DEL-BOM on 21 Oct.
 */
@Entity
@Table(name = "flights",
        uniqueConstraints = @UniqueConstraint(name = "ux_flight_number_date", columnNames = {"flight_number", "departure_date"}),
        indexes = @Index(name = "ix_flight_route_date", columnList = "origin_code, destination_code, departure_date"))
@Getter
@Setter
@NoArgsConstructor
public class Flight {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "flight_seq")
    @SequenceGenerator(name = "flight_seq", sequenceName = "flight_seq", allocationSize = 50)
    private Long id;

    /** Marketing flight number including the airline designator, e.g. AX101. */
    @Column(name = "flight_number", nullable = false, length = 8)
    private String flightNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "origin_code")
    private Airport origin;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_code")
    private Airport destination;

    /** Scheduled departure date in the origin's local time. */
    @Column(name = "departure_date", nullable = false)
    private LocalDate departureDate;

    @Column(nullable = false)
    private Instant scheduledDeparture;

    @Column(nullable = false)
    private Instant scheduledArrival;

    private Instant estimatedDeparture;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private AircraftType aircraftType;

    @Column(length = 10)
    private String aircraftRegistration;

    @Column(length = 4)
    private String departureTerminal;

    @Column(length = 4)
    private String arrivalTerminal;

    @Column(length = 6)
    private String departureGate;

    @Column(nullable = false)
    private int distanceMiles;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private FlightStatus status = FlightStatus.SCHEDULED;

    @OneToMany(mappedBy = "flight", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("baseFare asc")
    private List<FlightFare> fares = new ArrayList<>();

    public void addFare(FlightFare fare) {
        fare.setFlight(this);
        fares.add(fare);
    }

    public int getDurationMinutes() {
        return (int) Duration.between(scheduledDeparture, scheduledArrival).toMinutes();
    }

    public LocalDateTime getDepartureLocal() {
        return LocalDateTime.ofInstant(scheduledDeparture, origin.zoneId());
    }

    public LocalDateTime getArrivalLocal() {
        return LocalDateTime.ofInstant(scheduledArrival, destination.zoneId());
    }

    public Instant getEffectiveDeparture() {
        return estimatedDeparture != null ? estimatedDeparture : scheduledDeparture;
    }

    public boolean isInternational() {
        return !origin.getCountryCode().equals(destination.getCountryCode());
    }

    public String getDisplayFlightNumber() {
        return flightNumber.substring(0, 2) + " " + flightNumber.substring(2);
    }
}
