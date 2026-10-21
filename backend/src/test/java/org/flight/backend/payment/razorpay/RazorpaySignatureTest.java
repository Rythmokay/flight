package org.flight.backend.payment.razorpay;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RazorpaySignatureTest {

    private static final String SECRET = "test_secret";

    @Test
    void acceptsSignatureComputedOverOrderAndPaymentIds() {
        String signature = RazorpaySignature.hmacSha256Hex("order_ABC|pay_XYZ", SECRET);
        assertThat(RazorpaySignature.isValid("order_ABC", "pay_XYZ", signature, SECRET)).isTrue();
    }

    @Test
    void matchesKnownHmacVector() {
        // HMAC-SHA256("order_ABC|pay_XYZ", "test_secret"), computed independently with Python's hmac module.
        assertThat(RazorpaySignature.hmacSha256Hex("order_ABC|pay_XYZ", SECRET))
                .isEqualTo("15656b40fea6f2159b578efa459e969de9f5e223fb8a08393e274ac578d9d005");
    }

    @Test
    void rejectsTamperedPaymentIdOrWrongSecret() {
        String signature = RazorpaySignature.hmacSha256Hex("order_ABC|pay_XYZ", SECRET);
        assertThat(RazorpaySignature.isValid("order_ABC", "pay_OTHER", signature, SECRET)).isFalse();
        assertThat(RazorpaySignature.isValid("order_ABC", "pay_XYZ", signature, "another_secret")).isFalse();
        assertThat(RazorpaySignature.isValid("order_ABC", "pay_XYZ", null, SECRET)).isFalse();
    }
}
