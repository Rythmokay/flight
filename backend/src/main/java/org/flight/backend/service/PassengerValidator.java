package org.flight.backend.service;

import org.flight.backend.dto.request.PassengerRequest;
import org.flight.backend.exception.BusinessRuleException;
import org.flight.backend.model.Flight;
import org.flight.backend.model.enums.PassengerType;
import org.flight.backend.model.enums.Title;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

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

        for (int index = 0; index < passengers.size(); index++) {
            PassengerRequest passenger = passengers.get(index);
            String label = "Passenger " + (index + 1);

            validateAge(passenger, firstTravelDate, lastTravelDate, label);
            validateTitle(passenger, label);

            String nameKey = (passenger.firstName() + "|" + passenger.lastName() + "|" + passenger.dateOfBirth()).toLowerCase(Locale.ROOT);
            if (!uniqueNames.add(nameKey)) {
                throw new BusinessRuleException("DUPLICATE_PASSENGER",
                        label + " appears more than once. Each traveller can only be added once.");
            }

            if (international) {
                validateTravelDocument(passenger, lastTravelDate, label);
            }

            if (passenger.type() == PassengerType.INF) {
                Integer adultIndex = passenger.accompanyingAdultIndex();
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

    private void validateAge(PassengerRequest passenger, LocalDate firstTravelDate, LocalDate lastTravelDate, String label) {
        int ageAtDeparture = Period.between(passenger.dateOfBirth(), firstTravelDate).getYears();
        int ageOnReturn = Period.between(passenger.dateOfBirth(), lastTravelDate).getYears();
        if (passenger.dateOfBirth().isAfter(firstTravelDate)) {
            throw new BusinessRuleException("INVALID_DOB", label + ": date of birth cannot be after the travel date");
        }
        PassengerType type = passenger.type();
        boolean ageIsValid;
        if (type == PassengerType.INF) {
            // An infant must still be under 2 on the last flight of the trip.
            ageIsValid = ageOnReturn <= type.getMaximumAge();
        } else {
            ageIsValid = ageAtDeparture >= type.getMinimumAge() && ageAtDeparture <= type.getMaximumAge();
        }
        if (!ageIsValid) {
            String rule = switch (passenger.type()) {
                case ADT -> "adults must be 12 years or older on the date of travel";
                case CHD -> "children must be between 2 and 11 years old on the date of travel";
                case INF -> "infants must be under 2 years old for the entire journey";
            };
            throw new BusinessRuleException("AGE_MISMATCH", label + ": " + rule);
        }
    }

    private void validateTitle(PassengerRequest passenger, String label) {
        boolean valid = passenger.type() == PassengerType.ADT ? ADULT_TITLES.contains(passenger.title()) : MINOR_TITLES.contains(passenger.title());
        if (!valid) {
            throw new BusinessRuleException("INVALID_TITLE", passenger.type() == PassengerType.ADT
                    ? label + ": use Mr, Mrs, Ms or Dr for adults"
                    : label + ": use Mstr or Miss for children and infants");
        }
    }

    private void validateTravelDocument(PassengerRequest passenger, LocalDate lastTravelDate, String label) {
        if (isBlank(passenger.passportNumber()) || passenger.passportExpiry() == null
                || isBlank(passenger.passportIssuingCountry()) || isBlank(passenger.nationality())) {
            throw new BusinessRuleException("PASSPORT_REQUIRED",
                    label + ": passport details and nationality are required for international travel");
        }
        if (passenger.passportExpiry().isBefore(lastTravelDate.plusMonths(PASSPORT_VALIDITY_MONTHS))) {
            throw new BusinessRuleException("PASSPORT_VALIDITY", label
                    + ": passport must be valid for at least " + PASSPORT_VALIDITY_MONTHS + " months beyond your travel dates");
        }
    }

    private static long countOf(List<PassengerRequest> passengers, PassengerType type) {
        long count = 0;
        for (PassengerRequest passenger : passengers) {
            if (passenger.type() == type) {
                count++;
            }
        }
        return count;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
