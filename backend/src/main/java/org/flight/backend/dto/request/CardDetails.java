package org.flight.backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CardDetails(
        @NotBlank(message = "Name on card is required")
        @Size(max = 60) String holderName,
        @NotBlank(message = "Card number is required")
        @Pattern(regexp = "^[0-9 ]{12,23}$", message = "Enter a valid card number") String number,
        @NotNull(message = "Expiry month is required") @Min(1) @Max(12) Integer expiryMonth,
        @NotNull(message = "Expiry year is required") @Min(2000) @Max(2100) Integer expiryYear,
        @NotBlank(message = "Security code is required")
        @Pattern(regexp = "^\\d{3,4}$", message = "Enter the 3 or 4 digit security code") String cvv
) {

    public String digits() {
        return number.replace(" ", "");
    }

    @Override
    public String toString() {
        return "CardDetails[masked]";
    }
}
