package org.flight.backend.airport;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZoneId;

@Entity
@Table(name = "airports")
@Getter
@Setter
@NoArgsConstructor
public class Airport {

    /** Three-letter IATA location identifier, e.g. DEL. */
    @Id
    @Column(length = 3)
    private String iataCode;

    /** Four-letter ICAO location indicator, e.g. VIDP. */
    @Column(length = 4, nullable = false)
    private String icaoCode;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 80)
    private String city;

    @Column(nullable = false, length = 80)
    private String country;

    /** ISO 3166-1 alpha-2 country code. */
    @Column(nullable = false, length = 2)
    private String countryCode;

    /** IANA time zone identifier, e.g. Asia/Kolkata. */
    @Column(nullable = false, length = 40)
    private String timezone;

    private double latitude;

    private double longitude;

    public Airport(String iataCode, String icaoCode, String name, String city, String country,
                   String countryCode, String timezone, double latitude, double longitude) {
        this.iataCode = iataCode;
        this.icaoCode = icaoCode;
        this.name = name;
        this.city = city;
        this.country = country;
        this.countryCode = countryCode;
        this.timezone = timezone;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public ZoneId zoneId() {
        return ZoneId.of(timezone);
    }

    /** Great-circle distance in statute miles, used for pricing and loyalty accrual. */
    public int distanceMilesTo(Airport other) {
        double earthRadiusMiles = 3958.8;
        double lat1 = Math.toRadians(latitude);
        double lat2 = Math.toRadians(other.latitude);
        double dLat = lat2 - lat1;
        double dLon = Math.toRadians(other.longitude - longitude);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(dLon / 2), 2);
        return (int) Math.round(2 * earthRadiusMiles * Math.asin(Math.sqrt(a)));
    }
}
