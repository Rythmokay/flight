package org.flight.backend.model;

import org.flight.backend.model.enums.FareFamily;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Fare bucket for a flight: the published adult base fare and remaining inventory
 * for one fare family.
 */
@Entity
@Table(name = "flight_fares",
        uniqueConstraints = @UniqueConstraint(name = "ux_flight_fare_family", columnNames = {"flight_id", "fare_family"}))
@Getter
@Setter
@NoArgsConstructor
public class FlightFare {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "flight_fare_seq")
    @SequenceGenerator(name = "flight_fare_seq", sequenceName = "flight_fare_seq", allocationSize = 50)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id")
    private Flight flight;

    @Enumerated(EnumType.STRING)
    @Column(name = "fare_family", nullable = false, length = 20)
    private FareFamily fareFamily;

    /** Adult base fare, excluding taxes and fees. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal baseFare;

    @Column(nullable = false)
    private int seatsAvailable;

    @Version
    private long version;

    public FlightFare(FareFamily fareFamily, BigDecimal baseFare, int seatsAvailable) {
        this.fareFamily = fareFamily;
        this.baseFare = baseFare;
        this.seatsAvailable = seatsAvailable;
    }

    public void reserve(int seats) {
        if (seats > seatsAvailable) {
            throw new IllegalStateException("Insufficient inventory in fare bucket " + fareFamily);
        }
        seatsAvailable -= seats;
    }

    public void release(int seats) {
        seatsAvailable += seats;
    }
}
