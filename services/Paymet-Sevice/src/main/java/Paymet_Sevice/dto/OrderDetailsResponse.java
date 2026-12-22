package com.ecommerce.payment_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderDetailsResponse(
        Long orderId,
        Long productId,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal totalAmount,
        String status,
        LocalDateTime createdAt
) {}