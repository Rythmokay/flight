package org.flight.backend.seed;

import org.flight.backend.common.model.Gender;
import org.flight.backend.common.model.PassengerType;
import org.flight.backend.common.model.Title;

import java.time.LocalDate;

/** A passenger used when generating demo bookings. */
record DemoTraveller(PassengerType type, Title title, String firstName, String lastName, LocalDate dateOfBirth,
                     Gender gender, String frequentFlyerNumber, String passportNumber) {

    static DemoTraveller adult(Title title, String first, String last, LocalDate dob, String ffn, String passport) {
        Gender gender = title == Title.MR ? Gender.MALE : Gender.FEMALE;
        return new DemoTraveller(PassengerType.ADT, title, first, last, dob, gender, ffn, passport);
    }

    static DemoTraveller child(Title title, String first, String last, LocalDate dob, String passport) {
        Gender gender = title == Title.MSTR ? Gender.MALE : Gender.FEMALE;
        return new DemoTraveller(PassengerType.CHD, title, first, last, dob, gender, null, passport);
    }

    static DemoTraveller infant(Title title, String first, String last, LocalDate dob, String passport) {
        Gender gender = title == Title.MSTR ? Gender.MALE : Gender.FEMALE;
        return new DemoTraveller(PassengerType.INF, title, first, last, dob, gender, null, passport);
    }
}
