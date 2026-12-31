package order_service.com.order_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductDetailsResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        String category,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}