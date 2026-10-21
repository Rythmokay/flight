package org.flight.backend.seed;

import org.flight.backend.booking.BookingRepository;
import org.flight.backend.common.model.Gender;
import org.flight.backend.common.model.Title;
import org.flight.backend.flight.FlightRepository;
import org.flight.backend.flight.model.FareFamily;
import org.flight.backend.flight.model.Flight;
import org.flight.backend.flight.model.FlightStatus;
import org.flight.backend.payment.PaymentMethod;
import org.flight.backend.user.Role;
import org.flight.backend.user.User;
import org.flight.backend.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Random;

import static org.flight.backend.flight.model.FareFamily.*;
import static org.flight.backend.seed.DemoBookingStage.*;
import static org.flight.backend.seed.DemoTraveller.*;

/**
 * Populates a fresh database with members, a realistic spread of bookings in every lifecycle
 * state, and some operational disruption, so every screen of the application has data to show.
 */
@Component
public class DemoDataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    static final String DEMO_PASSWORD = "Demo@1234";

    private static final List<String> DOMESTIC = List.of("DEL", "BOM", "BLR", "MAA", "HYD", "CCU", "GOI", "COK", "AMD", "PNQ", "JAI", "LKO");
    private static final List<FareFamily> ECONOMY_FARES = List.of(ECONOMY_SAVER, ECONOMY_CLASSIC, ECONOMY_FLEX);
    private static final List<DemoBookingStage> MEMBER_STAGES = List.of(FLOWN, FLOWN, TICKETED, TICKETED_WITH_SEATS,
            TICKETED_WITH_SEATS, CHECKED_IN, CANCELLED, EXPIRED);
    private static final List<PaymentMethod> METHODS = List.of(PaymentMethod.CARD, PaymentMethod.UPI, PaymentMethod.NET_BANKING);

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
        transactionTemplate.executeWithoutResult(status -> {
            seedDemoMember();
            seedOtherMembers();
            seedDisruptions();
        });
        log.info("Loaded demo data: {} bookings for {} members", bookingRepository.count(), userRepository.count());
    }

    /** Ananya Sharma: one booking for every situation the customer screens handle. */
    private void seedDemoMember() {
        User user = userRepository.findByEmailIgnoreCase("demo@altairairways.com").orElseThrow();
        String ffn = user.getLoyaltyNumber();
        DemoTraveller ananya = adult(Title.MS, "Ananya", "Sharma", LocalDate.of(1992, 4, 18), ffn, "Z4821937");
        DemoTraveller rohan = adult(Title.MR, "Rohan", "Sharma", LocalDate.of(1990, 1, 2), null, "Z5532018");
        DemoTraveller aarav = child(Title.MSTR, "Aarav", "Sharma", LocalDate.of(2018, 6, 10), "Z7710245");
        DemoTraveller diya = infant(Title.MISS, "Diya", "Sharma", LocalDate.now().minusMonths(9), "Z9902113");
        DemoTraveller neha = adult(Title.MS, "Neha", "Kapoor", LocalDate.of(1993, 11, 23), null, null);

        // Past trips
        factory.create(user, FLOWN, PaymentMethod.CARD,
                List.of(new DemoLeg("DEL", "GOI", -12, 0, ECONOMY_CLASSIC), new DemoLeg("GOI", "DEL", -8, 1, ECONOMY_CLASSIC)),
                List.of(ananya, rohan));
        factory.create(user, FLOWN, PaymentMethod.UPI,
                List.of(new DemoLeg("BOM", "DXB", -5, 0, ECONOMY_FLEX)), List.of(ananya));

        // Departing tomorrow: one ready for check-in, one already checked in
        factory.create(user, TICKETED_WITH_SEATS, PaymentMethod.CARD,
                List.of(new DemoLeg("DEL", "BOM", 1, 2, ECONOMY_CLASSIC), new DemoLeg("BOM", "DEL", 4, 1, ECONOMY_SAVER)),
                List.of(ananya, rohan));
        factory.create(user, CHECKED_IN, PaymentMethod.NET_BANKING,
                List.of(new DemoLeg("BLR", "HYD", 1, 1, ECONOMY_FLEX)), List.of(ananya));

        // Family holiday in Business
        factory.create(user, TICKETED, PaymentMethod.CARD,
                List.of(new DemoLeg("DEL", "LHR", 18, 0, BUSINESS_FLEX), new DemoLeg("LHR", "DEL", 30, 0, BUSINESS_FLEX)),
                List.of(ananya, rohan, aarav, diya));

        // Cancelled, unpaid and lapsed reservations
        factory.create(user, CANCELLED, PaymentMethod.CARD,
                List.of(new DemoLeg("DEL", "CCU", 9, 0, ECONOMY_CLASSIC)), List.of(ananya));
        factory.create(user, HELD, PaymentMethod.CARD,
                List.of(new DemoLeg("BOM", "GOI", 21, 0, ECONOMY_SAVER)), List.of(ananya, neha));
        factory.create(user, EXPIRED, PaymentMethod.CARD,
                List.of(new DemoLeg("HYD", "COK", 6, 0, ECONOMY_SAVER)), List.of(ananya));
    }

    private void seedOtherMembers() {
        List<User> members = List.of(
                member(Title.MR, "Rahul", "Verma", "rahul.verma@example.com", "AX204518377", LocalDate.of(1985, 8, 14), 42_300),
                member(Title.MS, "Priya", "Nair", "priya.nair@example.com", "AX318204569", LocalDate.of(1988, 2, 3), 108_750),
                member(Title.MR, "Arjun", "Mehta", "arjun.mehta@example.com", "AX451903382", LocalDate.of(1996, 12, 1), 3_200),
                member(Title.MS, "Sara", "Thomas", "sara.thomas@example.com", "AX562017448", LocalDate.of(1991, 5, 27), 61_900),
                member(Title.MR, "Kabir", "Singh", "kabir.singh@example.com", "AX673390125", LocalDate.of(1983, 9, 9), 27_600),
                member(Title.MRS, "Meera", "Iyer", "meera.iyer@example.com", "AX784021936", LocalDate.of(1979, 3, 30), 12_450));

        Random random = new Random(20261021);
        for (User member : members) {
            DemoTraveller self = adult(member.getTitle(), member.getFirstName(), member.getLastName(),
                    member.getDateOfBirth(), member.getLoyaltyNumber(), "P" + member.getLoyaltyNumber().substring(4));
            for (int i = 0; i < 4; i++) {
                DemoBookingStage stage = MEMBER_STAGES.get(random.nextInt(MEMBER_STAGES.size()));
                String origin = DOMESTIC.get(random.nextInt(DOMESTIC.size()));
                String destination = DOMESTIC.get(random.nextInt(DOMESTIC.size()));
                if (origin.equals(destination)) {
                    destination = "DXB";
                }
                int day = switch (stage) {
                    case FLOWN -> -2 - random.nextInt(11);
                    case CHECKED_IN -> 1;
                    default -> 2 + random.nextInt(35);
                };
                FareFamily fare = ECONOMY_FARES.get(random.nextInt(ECONOMY_FARES.size()));
                // A return leg must stay on the same side of today (both flown, or both upcoming).
                boolean returnFits = day < 0 ? day + 4 < 0 : day + 4 <= 44;
                List<DemoLeg> legs = random.nextBoolean() && returnFits
                        ? List.of(new DemoLeg(origin, destination, day, random.nextInt(3), fare),
                                  new DemoLeg(destination, origin, day + 3 + random.nextInt(2), random.nextInt(3), fare))
                        : List.of(new DemoLeg(origin, destination, day, random.nextInt(3), fare));
                List<DemoTraveller> party = random.nextInt(3) == 0
                        ? List.of(self, adult(Title.MR, "Vikram", member.getLastName(), LocalDate.of(1987, 7, 7), null, "P7741902"))
                        : List.of(self);
                factory.create(member, stage, METHODS.get(random.nextInt(METHODS.size())), legs, party);
            }
        }
    }

    /** Delays and a cancellation on today's operation for the flight status and operations screens. */
    private void seedDisruptions() {
        Instant now = Instant.now();
        List<Flight> upcomingToday = flightRepository.findByDepartureDateOrderByScheduledDeparture(LocalDate.now()).stream()
                .filter(f -> f.getScheduledDeparture().isAfter(now.plus(Duration.ofHours(1))))
                .toList();
        int[] delays = {35, 70, 115};
        for (int i = 0; i < delays.length && i * 7 < upcomingToday.size(); i++) {
            Flight flight = upcomingToday.get(i * 7);
            flight.setStatus(FlightStatus.DELAYED);
            flight.setEstimatedDeparture(flight.getScheduledDeparture().plus(Duration.ofMinutes(delays[i])));
        }
        if (upcomingToday.size() > 30) {
            upcomingToday.get(upcomingToday.size() - 3).setStatus(FlightStatus.CANCELLED);
        }
    }

    private User member(Title title, String first, String last, String email, String loyaltyNumber,
                        LocalDate dob, long miles) {
        return userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            User user = new User();
            user.setTitle(title);
            user.setFirstName(first);
            user.setLastName(last);
            user.setEmail(email);
            user.setPhoneCountryCode("+91");
            user.setPhoneNumber("98" + loyaltyNumber.substring(3, 11));
            user.setDateOfBirth(dob);
            user.setGender(title == Title.MR ? Gender.MALE : Gender.FEMALE);
            user.setNationality("IN");
            user.setPasswordHash(passwordEncoder.encode(DEMO_PASSWORD));
            user.setRole(Role.CUSTOMER);
            user.setLoyaltyNumber(loyaltyNumber);
            user.creditMiles(miles);
            user.setCreatedAt(dob.plusYears(25).atStartOfDay(ZoneOffset.UTC).toInstant());
            return userRepository.save(user);
        });
    }
}
