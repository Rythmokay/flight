package org.flight.backend.booking.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.flight.backend.flight.model.FareFamily;
import org.flight.backend.flight.model.Flight;
import org.flight.backend.flight.model.FlightFare;

@Entity
@Table(name = "booking_segments")
@Getter
@Setter
@NoArgsConstructor
public class BookingSegment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id")
    private Flight flight;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_fare_id")
    private FlightFare fare;

    @Column(nullable = false)
    private int sequence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private SegmentDirection direction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FareFamily fareFamily;

    /** Reservation booking designator, e.g. V, M, Y. */
    @Column(nullable = false, length = 1)
    private String bookingClass;
}
