package org.flight.backend.seed;

import org.flight.backend.model.enums.Gender;
import org.flight.backend.model.enums.PassengerType;
import org.flight.backend.model.enums.Title;

import java.time.LocalDate;

/** A passenger used when generating demo bookings. */
record DemoTraveller(PassengerType type, Title title, String firstName, String lastName, LocalDate dateOfBirth,
                     Gender gender, String frequentFlyerNumber, String passportNumber) {

    /** An adult. Pass the frequent flyer number for a member, or null. */
    static DemoTraveller adult(Title title, String firstName, String lastName, LocalDate dateOfBirth,
                               String frequentFlyerNumber, String passportNumber) {
        Gender gender = title == Title.MR ? Gender.MALE : Gender.FEMALE;
        return new DemoTraveller(PassengerType.ADT, title, firstName, lastName, dateOfBirth, gender,
                frequentFlyerNumber, passportNumber);
    }

    /** A child (2-11 years old). Use the title MSTR for a boy or MISS for a girl. */
    static DemoTraveller child(Title title, String firstName, String lastName, LocalDate dateOfBirth,
                               String passportNumber) {
        Gender gender = title == Title.MSTR ? Gender.MALE : Gender.FEMALE;
        return new DemoTraveller(PassengerType.CHD, title, firstName, lastName, dateOfBirth, gender,
                null, passportNumber);
    }

    /** An infant (under 2), who sits on an adult's lap. Use the title MSTR or MISS. */
    static DemoTraveller infant(Title title, String firstName, String lastName, LocalDate dateOfBirth,
                                String passportNumber) {
        Gender gender = title == Title.MSTR ? Gender.MALE : Gender.FEMALE;
        return new DemoTraveller(PassengerType.INF, title, firstName, lastName, dateOfBirth, gender,
                null, passportNumber);
    }
}
