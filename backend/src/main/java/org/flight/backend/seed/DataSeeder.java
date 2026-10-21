package org.flight.backend.seed;

import org.flight.backend.model.User;
import org.flight.backend.model.enums.Gender;
import org.flight.backend.model.enums.Role;
import org.flight.backend.model.enums.Title;
import org.flight.backend.repository.AirportRepository;
import org.flight.backend.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Loads reference data (airports, schedule) and the default accounts on start-up.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final AirportRepository airportRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ScheduleGenerator scheduleGenerator;
    private final DemoDataSeeder demoDataSeeder;

    public DataSeeder(AirportRepository airportRepository, UserRepository userRepository,
                      PasswordEncoder passwordEncoder, ScheduleGenerator scheduleGenerator,
                      DemoDataSeeder demoDataSeeder) {
        this.airportRepository = airportRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.scheduleGenerator = scheduleGenerator;
        this.demoDataSeeder = demoDataSeeder;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedReferenceData();
        scheduleGenerator.extendSchedule();
        demoDataSeeder.seedIfEmpty();
    }

    void seedReferenceData() {
        if (airportRepository.count() == 0) {
            airportRepository.saveAll(AirportSeedData.airports());
            log.info("Loaded {} airports", airportRepository.count());
        }
        createUserIfMissing("admin@rythmairways.com", "Admin@1234", Role.ADMIN, Title.MR, "Operations", "Control", "AX000000001");
        createUserIfMissing("demo@rythmairways.com", DemoDataSeeder.DEMO_PASSWORD, Role.CUSTOMER, Title.MS, "Ananya", "Sharma", "AX100200300");
    }

    private void createUserIfMissing(String email, String password, Role role, Title title,
                                     String firstName, String lastName, String loyaltyNumber) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        user.setTitle(title);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhoneCountryCode("+91");
        user.setPhoneNumber("9876543210");
        user.setDateOfBirth(LocalDate.of(1992, 4, 18));
        user.setGender(title == Title.MR ? Gender.MALE : Gender.FEMALE);
        user.setNationality("IN");
        user.setLoyaltyNumber(loyaltyNumber);
        user.setCreatedAt(Instant.parse("2019-06-12T09:30:00Z"));
        user.creditMiles(role == Role.CUSTOMER ? 24_500 : 0);
        userRepository.save(user);
        log.info("Created {} account {}", role.name().toLowerCase(), email);
    }
}
