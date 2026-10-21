package org.flight.backend.controller;

import org.flight.backend.client.RazorpayClient;
import org.flight.backend.config.AppProperties;
import org.flight.backend.dto.response.PaymentConfigResponse;
import org.flight.backend.model.enums.PaymentProvider;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentConfigController {

    private final AppProperties properties;
    private final RazorpayClient razorpay;

    public PaymentConfigController(AppProperties properties, RazorpayClient razorpay) {
        this.properties = properties;
        this.razorpay = razorpay;
    }

    @GetMapping("/config")
    public PaymentConfigResponse config() {
        if (properties.payments().razorpayEnabled() && razorpay.isConfigured()) {
            return new PaymentConfigResponse(PaymentProvider.RAZORPAY, razorpay.keyId(), razorpay.keyId().startsWith("rzp_test_"));
        }
        return new PaymentConfigResponse(PaymentProvider.SANDBOX, null, true);
    }
}
