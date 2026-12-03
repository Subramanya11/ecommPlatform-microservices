package com.ecommerce.product_service.repository;

import com.ecommerce.product_service.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository
        extends JpaRepository<Product, Long>,
        JpaSpecificationExecutor<Product> {
            @Modifying
            @Query("""
                UPDATE Product p
                SET p.stockQuantity = p.stockQuantity - :quantity,
                    p.updatedAt = CURRENT_TIMESTAMP
                WHERE p.id = :productId
                  AND p.stockQuantity >= :quantity
                  AND p.active = true
                """)
            int reserveStockIfAvailable(
                    @Param("productId") Long productId,
                    @Param("quantity") Integer quantity
            );

            @Modifying
            @Query("""
            UPDATE Product p
            SET p.stockQuantity = p.stockQuantity + :quantity,
                p.updatedAt = CURRENT_TIMESTAMP
            WHERE p.id = :productId
            """)
            int releaseStock(
                    @Param("productId") Long productId,
                    @Param("quantity") Integer quantity
            );
}