package com.ecommerce.payment_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record InitiatePaymentRequest(

        @NotNull(message = "Order ID is required")
        @Positive(message = "Order ID must be positive")
        Long orderId

) {}