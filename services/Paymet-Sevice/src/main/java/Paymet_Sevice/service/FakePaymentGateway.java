package com.ecommerce.payment_service.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class FakePaymentGateway implements PaymentGateway {

    @Override
    public PaymentResult processPayment(
            Long orderId,
            BigDecimal amount
    ) {

        // Simulate a successful external payment transaction.
        String reference = "SIM-" + UUID.randomUUID();

        return new PaymentResult(true, reference);
    }
}