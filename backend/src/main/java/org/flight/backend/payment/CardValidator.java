package org.flight.backend.payment;

import org.flight.backend.common.exception.BusinessRuleException;
import org.flight.backend.payment.dto.CardDetails;
import org.springframework.stereotype.Component;

import java.time.YearMonth;

@Component
public class CardValidator {

    public String validateAndDetectBrand(CardDetails card) {
        String digits = card.digits();
        if (!passesLuhn(digits)) {
            throw new BusinessRuleException("INVALID_CARD", "The card number is not valid");
        }
        if (YearMonth.of(card.expiryYear(), card.expiryMonth()).isBefore(YearMonth.now())) {
            throw new BusinessRuleException("CARD_EXPIRED", "This card has expired");
        }
        String brand = detectBrand(digits);
        int expectedCvvLength = "American Express".equals(brand) ? 4 : 3;
        if (card.cvv().length() != expectedCvvLength) {
            throw new BusinessRuleException("INVALID_CVV", "Enter the " + expectedCvvLength + " digit security code");
        }
        return brand;
    }

    static boolean passesLuhn(String digits) {
        if (digits.length() < 12 || digits.length() > 19) {
            return false;
        }
        int sum = 0;
        boolean alternate = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int n = digits.charAt(i) - '0';
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n -= 9;
                }
            }
            sum += n;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    static String detectBrand(String digits) {
        if (digits.startsWith("34") || digits.startsWith("37")) {
            return "American Express";
        }
        if (digits.startsWith("4")) {
            return "Visa";
        }
        int prefix2 = Integer.parseInt(digits.substring(0, 2));
        int prefix4 = Integer.parseInt(digits.substring(0, 4));
        if ((prefix2 >= 51 && prefix2 <= 55) || (prefix4 >= 2221 && prefix4 <= 2720)) {
            return "Mastercard";
        }
        if (digits.startsWith("60") || digits.startsWith("65") || digits.startsWith("81")
                || digits.startsWith("82") || digits.startsWith("508")) {
            return "RuPay";
        }
        return "Card";
    }
}
