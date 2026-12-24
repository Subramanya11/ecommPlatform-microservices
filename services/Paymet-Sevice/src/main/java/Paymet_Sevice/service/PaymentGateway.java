package com.ecommerce.payment_service.service;

import java.math.BigDecimal;

public interface PaymentGateway {

    PaymentResult processPayment(
            Long orderId,
            BigDecimal amount
    );

    record PaymentResult(
            boolean successful,
            String reference
    ) {
    }
}