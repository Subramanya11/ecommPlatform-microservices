package com.ecommerce.payment_service.dto;

import com.ecommerce.payment_service.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long paymentId,
        Long orderId,
        BigDecimal amount,
        PaymentStatus status,
        String paymentReference,
        LocalDateTime createdAt
) {}