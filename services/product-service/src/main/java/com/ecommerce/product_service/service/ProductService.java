
package com.ecommerce.product_service.service;

import com.ecommerce.product_service.dto.ProductRequest;
import com.ecommerce.product_service.dto.ProductResponse;
import org.springframework.data.domain.Page;

import java.util.List;
import java.math.BigDecimal;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

//    List<ProductResponse> getAllProducts();
    Page<ProductResponse> getAllProducts(
            String keyword,
            String category,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sortBy,
            String direction
    );


    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);

    void reserveStock(Long productId, Integer quantity);
    void releaseStock(Long productId, Integer quantity);
}
