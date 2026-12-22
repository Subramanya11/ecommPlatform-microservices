package order_service.com.order_service.dto;

import order_service.com.order_service.entity.OrderStatus;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public record OrderResponse(
        Long orderId,
        Long productId,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal totalAmount,
        OrderStatus status,
        LocalDateTime createdAt
) {}