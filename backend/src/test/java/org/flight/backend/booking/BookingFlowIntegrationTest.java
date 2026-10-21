package org.flight.backend.booking;

import org.flight.backend.auth.AuthService;
import org.flight.backend.auth.dto.LoginRequest;
import org.flight.backend.booking.dto.BookingResponse;
import org.flight.backend.booking.dto.ContactDetails;
import org.flight.backend.booking.dto.CreateBookingRequest;
import org.flight.backend.booking.dto.PassengerRequest;
import org.flight.backend.booking.model.BookingStatus;
import org.flight.backend.booking.model.TripType;
import org.flight.backend.common.exception.BusinessRuleException;
import org.flight.backend.common.model.Gender;
import org.flight.backend.common.model.PassengerType;
import org.flight.backend.common.model.Title;
import org.flight.backend.flight.FlightSearchService;
import org.flight.backend.flight.dto.FareOptionResponse;
import org.flight.backend.flight.dto.FlightSearchRequest;
import org.flight.backend.flight.dto.FlightSearchResponse;
import org.flight.backend.flight.model.CabinClass;
import org.flight.backend.payment.PaymentMethod;
import org.flight.backend.payment.dto.CardDetails;
import org.flight.backend.payment.dto.PaymentRequest;
import org.flight.backend.payment.dto.PaymentResponse;
import org.flight.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Exercises search, reservation, payment/ticketing and cancellation against the seeded schedule.
 */
@SpringBootTest
class BookingFlowIntegrationTest {

    @Autowired FlightSearchService searchService;
    @Autowired BookingService bookingService;
    @Autowired ManageBookingService manageBookingService;
    @Autowired UserRepository userRepository;
    @Autowired AuthService authService;

    @Test
    void searchBookPayAndCancel() {
        Long memberId = userRepository.findByEmailIgnoreCase("demo@altairairways.com").orElseThrow().getId();
        FareOptionResponse fare = firstAvailableFare("DEL", "BOM", LocalDate.now().plusDays(3));

        BookingResponse held = bookingService.create(memberId, oneWay(fare, adult("Sharma", "AX100200300")));
        assertThat(held.status()).isEqualTo(BookingStatus.HELD);
        assertThat(held.pnr()).hasSize(6);
        assertThat(held.actions().canPay()).isTrue();

        PaymentResponse declined = manageBookingService.pay(held.pnr(), payWith("4000000000000002"), null, "Sharma");
        assertThat(declined.approved()).isFalse();
        assertThat(declined.booking().status()).isEqualTo(BookingStatus.HELD);

        PaymentResponse paid = manageBookingService.pay(held.pnr(), payWith("4111111111111111"), null, "Sharma");
        assertThat(paid.approved()).isTrue();
        assertThat(paid.booking().status()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(paid.booking().passengers().getFirst().ticketNumber()).startsWith("784").hasSize(13);

        BookingResponse cancelled = manageBookingService.cancel(held.pnr(), null, "sharma");
        assertThat(cancelled.status()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(cancelled.refundAmount()).isPositive();
    }

    @Test
    void rejectsInfantWithoutAccompanyingAdultRatio() {
        Long memberId = userRepository.findByEmailIgnoreCase("demo@altairairways.com").orElseThrow().getId();
        FareOptionResponse fare = firstAvailableFare("BOM", "BLR", LocalDate.now().plusDays(4));
        PassengerRequest infant = new PassengerRequest(PassengerType.INF, Title.MISS, "Diya", "Rao",
                LocalDate.now().minusMonths(8), Gender.FEMALE, "IN", null, null, null, null, null, null, null);

        assertThatThrownBy(() -> bookingService.create(memberId, oneWay(fare, adult("Rao", null), infant)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("select the adult");
    }

    @Test
    void membersCanSignInWithLoyaltyNumber() {
        assertThat(authService.login(new LoginRequest("AX100200300", "Demo@1234")).accessToken()).isNotBlank();
    }

    private FareOptionResponse firstAvailableFare(String origin, String destination, LocalDate date) {
        FlightSearchResponse results = searchService.search(
                new FlightSearchRequest(origin, destination, date, null, 1, 0, 0, CabinClass.ECONOMY));
        return results.outbound().stream()
                .flatMap(option -> option.fares().stream())
                .filter(FareOptionResponse::available)
                .findFirst()
                .orElseThrow();
    }

    private CreateBookingRequest oneWay(FareOptionResponse fare, PassengerRequest... passengers) {
        return new CreateBookingRequest(TripType.ONE_WAY, List.of(fare.fareId()), List.of(passengers),
                new ContactDetails("demo@altairairways.com", "+91", "9876543210"));
    }

    private PassengerRequest adult(String lastName, String loyaltyNumber) {
        return new PassengerRequest(PassengerType.ADT, Title.MS, "Ananya", lastName, LocalDate.of(1992, 4, 18),
                Gender.FEMALE, "IN", null, null, null, loyaltyNumber, null, null, null);
    }

    private PaymentRequest payWith(String cardNumber) {
        CardDetails card = new CardDetails("ANANYA SHARMA", cardNumber, 12, YearMonth.now().getYear() + 2, "123");
        return new PaymentRequest(PaymentMethod.CARD, card, null, null, true);
    }
}
