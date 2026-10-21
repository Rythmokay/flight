package org.flight.backend.booking;

import org.flight.backend.booking.dto.PassengerRequest;
import org.flight.backend.common.exception.BusinessRuleException;
import org.flight.backend.common.model.PassengerType;
import org.flight.backend.common.model.Title;
import org.flight.backend.flight.model.Flight;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;

/**
 * Validates the passenger list of a new reservation against airline acceptance rules:
 * passenger type ages, infant-to-adult ratio, name titles and travel document requirements.
 */
@Component
public class PassengerValidator {

    /** Passports must remain valid for at least six months beyond the date of travel. */
    private static final int PASSPORT_VALIDITY_MONTHS = 6;
    private static final Set<Title> ADULT_TITLES = EnumSet.of(Title.MR, Title.MRS, Title.MS, Title.DR);
    private static final Set<Title> MINOR_TITLES = EnumSet.of(Title.MSTR, Title.MISS);

    public void validate(List<PassengerRequest> passengers, List<Flight> flights, int maxSeatedPassengers) {
        long adults = countOf(passengers, PassengerType.ADT);
        long infants = countOf(passengers, PassengerType.INF);
        long seated = passengers.size() - infants;

        if (adults == 0) {
            throw new BusinessRuleException("ADULT_REQUIRED", "At least one adult (12+ years) must travel on the booking");
        }
        if (seated > maxSeatedPassengers) {
            throw new BusinessRuleException("TOO_MANY_PASSENGERS",
                    "A maximum of " + maxSeatedPassengers + " passengers (excluding infants) can be booked together");
        }
        if (infants > adults) {
            throw new BusinessRuleException("INFANT_RATIO", "Each infant must travel on the lap of a different adult");
        }

        LocalDate firstTravelDate = flights.getFirst().getDepartureDate();
        LocalDate lastTravelDate = flights.getLast().getDepartureDate();
        boolean international = flights.stream().anyMatch(Flight::isInternational);

        Set<String> uniqueNames = new HashSet<>();
        Set<Integer> adultsWithInfant = new HashSet<>();

        for (int i = 0; i < passengers.size(); i++) {
            PassengerRequest p = passengers.get(i);
            String label = "Passenger " + (i + 1);

            validateAge(p, firstTravelDate, lastTravelDate, label);
            validateTitle(p, label);

            String nameKey = (p.firstName() + "|" + p.lastName() + "|" + p.dateOfBirth()).toLowerCase(Locale.ROOT);
            if (!uniqueNames.add(nameKey)) {
                throw new BusinessRuleException("DUPLICATE_PASSENGER",
                        label + " appears more than once. Each traveller can only be added once.");
            }

            if (international) {
                validateTravelDocument(p, lastTravelDate, label);
            }

            if (p.type() == PassengerType.INF) {
                Integer adultIndex = p.accompanyingAdultIndex();
                if (adultIndex == null || adultIndex < 0 || adultIndex >= passengers.size()
                        || passengers.get(adultIndex).type() != PassengerType.ADT) {
                    throw new BusinessRuleException("INFANT_ADULT_REQUIRED",
                            label + ": select the adult this infant will travel with");
                }
                if (!adultsWithInfant.add(adultIndex)) {
                    throw new BusinessRuleException("INFANT_RATIO", "An adult can travel with only one infant on their lap");
                }
            }
        }
    }

    private void validateAge(PassengerRequest p, LocalDate firstTravelDate, LocalDate lastTravelDate, String label) {
        int ageAtDeparture = Period.between(p.dateOfBirth(), firstTravelDate).getYears();
        int ageOnReturn = Period.between(p.dateOfBirth(), lastTravelDate).getYears();
        if (p.dateOfBirth().isAfter(firstTravelDate)) {
            throw new BusinessRuleException("INVALID_DOB", label + ": date of birth cannot be after the travel date");
        }
        boolean ok = switch (p.type()) {
            case ADT -> ageAtDeparture >= 12;
            case CHD -> ageAtDeparture >= 2 && ageAtDeparture <= 11;
            case INF -> ageOnReturn < 2;
        };
        if (!ok) {
            String rule = switch (p.type()) {
                case ADT -> "adults must be 12 years or older on the date of travel";
                case CHD -> "children must be between 2 and 11 years old on the date of travel";
                case INF -> "infants must be under 2 years old for the entire journey";
            };
            throw new BusinessRuleException("AGE_MISMATCH", label + ": " + rule);
        }
    }

    private void validateTitle(PassengerRequest p, String label) {
        boolean valid = p.type() == PassengerType.ADT ? ADULT_TITLES.contains(p.title()) : MINOR_TITLES.contains(p.title());
        if (!valid) {
            throw new BusinessRuleException("INVALID_TITLE", p.type() == PassengerType.ADT
                    ? label + ": use Mr, Mrs, Ms or Dr for adults"
                    : label + ": use Mstr or Miss for children and infants");
        }
    }

    private void validateTravelDocument(PassengerRequest p, LocalDate lastTravelDate, String label) {
        if (isBlank(p.passportNumber()) || p.passportExpiry() == null
                || isBlank(p.passportIssuingCountry()) || isBlank(p.nationality())) {
            throw new BusinessRuleException("PASSPORT_REQUIRED",
                    label + ": passport details and nationality are required for international travel");
        }
        if (p.passportExpiry().isBefore(lastTravelDate.plusMonths(PASSPORT_VALIDITY_MONTHS))) {
            throw new BusinessRuleException("PASSPORT_VALIDITY", label
                    + ": passport must be valid for at least " + PASSPORT_VALIDITY_MONTHS + " months beyond your travel dates");
        }
    }

    private static long countOf(List<PassengerRequest> passengers, PassengerType type) {
        return passengers.stream().filter(p -> p.type() == type).count();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
