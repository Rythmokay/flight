package org.flight.backend.seed;

import org.flight.backend.model.Flight;
import org.flight.backend.model.User;
import org.flight.backend.model.enums.FareFamily;
import org.flight.backend.model.enums.FlightStatus;
import org.flight.backend.model.enums.Gender;
import org.flight.backend.model.enums.PaymentMethod;
import org.flight.backend.model.enums.Role;
import org.flight.backend.model.enums.Title;
import org.flight.backend.repository.BookingRepository;
import org.flight.backend.repository.FlightRepository;
import org.flight.backend.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Populates a fresh database with members, a realistic spread of bookings in every lifecycle
 * state, and some operational disruption, so every screen of the application has data to show.
 */
@Component
public class DemoDataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    static final String DEMO_PASSWORD = "Demo@1234";

    private static final List<String> DOMESTIC_AIRPORTS = List.of(
            "DEL", "BOM", "BLR", "MAA", "HYD", "CCU", "GOI", "COK", "AMD", "PNQ", "JAI", "LKO");
    private static final List<FareFamily> ECONOMY_FARES = List.of(
            FareFamily.ECONOMY_SAVER, FareFamily.ECONOMY_CLASSIC, FareFamily.ECONOMY_FLEX);
    /** The mix of booking states given to the other demo members (FLOWN twice, so it is more common). */
    private static final List<DemoBookingStage> MEMBER_STAGES = List.of(
            DemoBookingStage.FLOWN,
            DemoBookingStage.FLOWN,
            DemoBookingStage.TICKETED,
            DemoBookingStage.TICKETED_WITH_SEATS,
            DemoBookingStage.TICKETED_WITH_SEATS,
            DemoBookingStage.CHECKED_IN,
            DemoBookingStage.CANCELLED,
            DemoBookingStage.EXPIRED);
    private static final List<PaymentMethod> PAYMENT_METHODS = List.of(
            PaymentMethod.CARD, PaymentMethod.UPI, PaymentMethod.NET_BANKING);

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final DemoBookingFactory factory;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transactionTemplate;

    public DemoDataSeeder(UserRepository userRepository, BookingRepository bookingRepository,
                          FlightRepository flightRepository, DemoBookingFactory factory,
                          PasswordEncoder passwordEncoder, TransactionTemplate transactionTemplate) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.factory = factory;
        this.passwordEncoder = passwordEncoder;
        this.transactionTemplate = transactionTemplate;
    }

    public void seedIfEmpty() {
        if (bookingRepository.count() > 0) {
            return;
        }
        // Save everything in one database transaction: all of the demo data, or none of it.
        transactionTemplate.executeWithoutResult(status -> {
            seedDemoMember();
            seedOtherMembers();
            seedDisruptions();
        });
        log.info("Loaded demo data: {} bookings for {} members", bookingRepository.count(), userRepository.count());
    }

    /** Ananya Sharma: one booking for every situation the customer screens handle. */
    private void seedDemoMember() {
        User user = userRepository.findByEmailIgnoreCase("demo@rythmairways.com").orElseThrow();
        String loyaltyNumber = user.getLoyaltyNumber();
        DemoTraveller ananya = DemoTraveller.adult(Title.MS, "Ananya", "Sharma", LocalDate.of(1992, 4, 18), loyaltyNumber, "Z4821937");
        DemoTraveller rohan = DemoTraveller.adult(Title.MR, "Rohan", "Sharma", LocalDate.of(1990, 1, 2), null, "Z5532018");
        DemoTraveller aarav = DemoTraveller.child(Title.MSTR, "Aarav", "Sharma", LocalDate.of(2018, 6, 10), "Z7710245");
        DemoTraveller diya = DemoTraveller.infant(Title.MISS, "Diya", "Sharma", LocalDate.now().minusMonths(9), "Z9902113");
        DemoTraveller neha = DemoTraveller.adult(Title.MS, "Neha", "Kapoor", LocalDate.of(1993, 11, 23), null, null);

        // Past trips
        DemoLeg goaOutbound = new DemoLeg("DEL", "GOI", -12, 0, FareFamily.ECONOMY_CLASSIC);
        DemoLeg goaReturn = new DemoLeg("GOI", "DEL", -8, 1, FareFamily.ECONOMY_CLASSIC);
        factory.create(user, DemoBookingStage.FLOWN, PaymentMethod.CARD, List.of(goaOutbound, goaReturn), List.of(ananya, rohan));

        DemoLeg dubaiFlight = new DemoLeg("BOM", "DXB", -5, 0, FareFamily.ECONOMY_FLEX);
        factory.create(user, DemoBookingStage.FLOWN, PaymentMethod.UPI, List.of(dubaiFlight), List.of(ananya));

        // Departing tomorrow: one ready for check-in, one already checked in
        DemoLeg mumbaiOutbound = new DemoLeg("DEL", "BOM", 1, 2, FareFamily.ECONOMY_CLASSIC);
        DemoLeg mumbaiReturn = new DemoLeg("BOM", "DEL", 4, 1, FareFamily.ECONOMY_SAVER);
        factory.create(user, DemoBookingStage.TICKETED_WITH_SEATS, PaymentMethod.CARD,
                List.of(mumbaiOutbound, mumbaiReturn), List.of(ananya, rohan));

        DemoLeg hyderabadFlight = new DemoLeg("BLR", "HYD", 1, 1, FareFamily.ECONOMY_FLEX);
        factory.create(user, DemoBookingStage.CHECKED_IN, PaymentMethod.NET_BANKING, List.of(hyderabadFlight), List.of(ananya));

        // Family holiday in Business
        DemoLeg londonOutbound = new DemoLeg("DEL", "LHR", 18, 0, FareFamily.BUSINESS_FLEX);
        DemoLeg londonReturn = new DemoLeg("LHR", "DEL", 30, 0, FareFamily.BUSINESS_FLEX);
        factory.create(user, DemoBookingStage.TICKETED, PaymentMethod.CARD,
                List.of(londonOutbound, londonReturn), List.of(ananya, rohan, aarav, diya));

        // Cancelled, unpaid and lapsed reservations
        DemoLeg kolkataFlight = new DemoLeg("DEL", "CCU", 9, 0, FareFamily.ECONOMY_CLASSIC);
        factory.create(user, DemoBookingStage.CANCELLED, PaymentMethod.CARD, List.of(kolkataFlight), List.of(ananya));

        DemoLeg goaFlight = new DemoLeg("BOM", "GOI", 21, 0, FareFamily.ECONOMY_SAVER);
        factory.create(user, DemoBookingStage.HELD, PaymentMethod.CARD, List.of(goaFlight), List.of(ananya, neha));

        DemoLeg kochiFlight = new DemoLeg("HYD", "COK", 6, 0, FareFamily.ECONOMY_SAVER);
        factory.create(user, DemoBookingStage.EXPIRED, PaymentMethod.CARD, List.of(kochiFlight), List.of(ananya));
    }

    /** Six more members, each with 4 random bookings, so the admin screens have plenty to show. */
    private void seedOtherMembers() {
        List<User> members = List.of(
                createMember(Title.MR, "Rahul", "Verma", "rahul.verma@example.com", "AX204518377", LocalDate.of(1985, 8, 14), 42_300),
                createMember(Title.MS, "Priya", "Nair", "priya.nair@example.com", "AX318204569", LocalDate.of(1988, 2, 3), 108_750),
                createMember(Title.MR, "Arjun", "Mehta", "arjun.mehta@example.com", "AX451903382", LocalDate.of(1996, 12, 1), 3_200),
                createMember(Title.MS, "Sara", "Thomas", "sara.thomas@example.com", "AX562017448", LocalDate.of(1991, 5, 27), 61_900),
                createMember(Title.MR, "Kabir", "Singh", "kabir.singh@example.com", "AX673390125", LocalDate.of(1983, 9, 9), 27_600),
                createMember(Title.MRS, "Meera", "Iyer", "meera.iyer@example.com", "AX784021936", LocalDate.of(1979, 3, 30), 12_450));

        // A fixed seed makes the "random" bookings the same on every fresh database.
        Random random = new Random(20261021);
        for (User member : members) {
            DemoTraveller memberAsPassenger = DemoTraveller.adult(member.getTitle(), member.getFirstName(),
                    member.getLastName(), member.getDateOfBirth(), member.getLoyaltyNumber(),
                    "P" + member.getLoyaltyNumber().substring(4));

            for (int bookingNumber = 0; bookingNumber < 4; bookingNumber++) {
                DemoBookingStage stage = pickRandom(MEMBER_STAGES, random);
                String origin = pickRandom(DOMESTIC_AIRPORTS, random);
                String destination = pickRandom(DOMESTIC_AIRPORTS, random);
                if (origin.equals(destination)) {
                    destination = "DXB";
                }
                FareFamily fareFamily = pickRandom(ECONOMY_FARES, random);
                int daysFromToday = chooseTravelDay(stage, random);

                List<DemoLeg> flights = new ArrayList<>();
                flights.add(new DemoLeg(origin, destination, daysFromToday, random.nextInt(3), fareFamily));

                // Sometimes add a return flight 3-4 days later. It must stay on the same side of today:
                // both flights already flown, or both still to come (within the 45-day schedule).
                boolean returnFitsSchedule = daysFromToday < 0 ? daysFromToday + 4 < 0 : daysFromToday + 4 <= 44;
                if (random.nextBoolean() && returnFitsSchedule) {
                    int returnDay = daysFromToday + 3 + random.nextInt(2);
                    flights.add(new DemoLeg(destination, origin, returnDay, random.nextInt(3), fareFamily));
                }

                List<DemoTraveller> passengers = new ArrayList<>();
                passengers.add(memberAsPassenger);
                if (random.nextInt(3) == 0) {
                    // About one booking in three has a travelling companion.
                    passengers.add(DemoTraveller.adult(Title.MR, "Vikram", member.getLastName(),
                            LocalDate.of(1987, 7, 7), null, "P7741902"));
                }

                factory.create(member, stage, pickRandom(PAYMENT_METHODS, random), flights, passengers);
            }
        }
    }

    /** Past bookings fly 2-12 days ago, check-in bookings fly tomorrow, the rest in 2-36 days. */
    private int chooseTravelDay(DemoBookingStage stage, Random random) {
        if (stage == DemoBookingStage.FLOWN) {
            return -2 - random.nextInt(11);
        }
        if (stage == DemoBookingStage.CHECKED_IN) {
            return 1;
        }
        return 2 + random.nextInt(35);
    }

    private static <T> T pickRandom(List<T> items, Random random) {
        return items.get(random.nextInt(items.size()));
    }

    /** Delays three of today's flights and cancels one, so the flight status screen has something to show. */
    private void seedDisruptions() {
        // Only change flights leaving more than an hour from now.
        Instant oneHourFromNow = Instant.now().plus(Duration.ofHours(1));
        List<Flight> upcomingFlights = new ArrayList<>();
        for (Flight flight : flightRepository.findByDepartureDateOrderByScheduledDeparture(LocalDate.now())) {
            if (flight.getScheduledDeparture().isAfter(oneHourFromNow)) {
                upcomingFlights.add(flight);
            }
        }

        // Delay the 1st, 8th and 15th upcoming flight by 35, 70 and 115 minutes.
        List<Integer> delayMinutes = List.of(35, 70, 115);
        for (int delayNumber = 0; delayNumber < delayMinutes.size(); delayNumber++) {
            int flightIndex = delayNumber * 7;
            if (flightIndex >= upcomingFlights.size()) {
                break;
            }
            Flight flight = upcomingFlights.get(flightIndex);
            Duration delay = Duration.ofMinutes(delayMinutes.get(delayNumber));
            flight.setStatus(FlightStatus.DELAYED);
            flight.setEstimatedDeparture(flight.getScheduledDeparture().plus(delay));
        }

        // Cancel one of the last flights of the day.
        if (upcomingFlights.size() > 30) {
            Flight flight = upcomingFlights.get(upcomingFlights.size() - 3);
            flight.setStatus(FlightStatus.CANCELLED);
        }
    }

    /** Creates a demo member with the password Demo@1234, or returns them if they already exist. */
    private User createMember(Title title, String firstName, String lastName, String email, String loyaltyNumber,
                              LocalDate dateOfBirth, long miles) {
        Optional<User> existingUser = userRepository.findByEmailIgnoreCase(email);
        if (existingUser.isPresent()) {
            return existingUser.get();
        }

        User user = new User();
        user.setTitle(title);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPhoneCountryCode("+91");
        user.setPhoneNumber("98" + loyaltyNumber.substring(3, 11));
        user.setDateOfBirth(dateOfBirth);
        user.setGender(title == Title.MR ? Gender.MALE : Gender.FEMALE);
        user.setNationality("IN");
        user.setPasswordHash(passwordEncoder.encode(DEMO_PASSWORD));
        user.setRole(Role.CUSTOMER);
        user.setLoyaltyNumber(loyaltyNumber);
        user.creditMiles(miles);
        // Pretend they joined on their 25th birthday.
        user.setCreatedAt(dateOfBirth.plusYears(25).atStartOfDay(ZoneOffset.UTC).toInstant());
        return userRepository.save(user);
    }
}
