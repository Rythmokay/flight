package org.flight.backend.payment;

import org.flight.backend.common.exception.BusinessRuleException;
import org.flight.backend.payment.dto.CardDetails;
import org.junit.jupiter.api.Test;

import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CardValidatorTest {

    private final CardValidator validator = new CardValidator();
    private final int nextYear = YearMonth.now().getYear() + 1;

    @Test
    void acceptsValidVisaAndDetectsBrand() {
        assertThat(validator.validateAndDetectBrand(card("4111 1111 1111 1111", "123"))).isEqualTo("Visa");
    }

    @Test
    void detectsOtherBrands() {
        assertThat(CardValidator.detectBrand("5555555555554444")).isEqualTo("Mastercard");
        assertThat(CardValidator.detectBrand("378282246310005")).isEqualTo("American Express");
        assertThat(CardValidator.detectBrand("6070000000000000")).isEqualTo("RuPay");
    }

    @Test
    void rejectsNumberFailingLuhnCheck() {
        assertThatThrownBy(() -> validator.validateAndDetectBrand(card("4111 1111 1111 1112", "123")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("not valid");
    }

    @Test
    void requiresFourDigitCvvForAmex() {
        assertThatThrownBy(() -> validator.validateAndDetectBrand(card("378282246310005", "123")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("4 digit");
    }

    @Test
    void rejectsExpiredCard() {
        CardDetails expired = new CardDetails("A TRAVELLER", "4111111111111111", 1, 2020, "123");
        assertThatThrownBy(() -> validator.validateAndDetectBrand(expired)).hasMessageContaining("expired");
    }

    private CardDetails card(String number, String cvv) {
        return new CardDetails("A TRAVELLER", number, 12, nextYear, cvv);
    }
}
