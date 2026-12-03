
package com.ecommerce.product_service.service;

import com.ecommerce.product_service.dto.ProductRequest;
import com.ecommerce.product_service.dto.ProductResponse;
import com.ecommerce.product_service.entity.Product;
import com.ecommerce.product_service.exception.ProductNotFoundException;
import com.ecommerce.product_service.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import com.ecommerce.product_service.repository.specification.ProductSpecification;
import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;
import com.ecommerce.product_service.exception.InsufficientStockException;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ProductResponse createProduct(ProductRequest request) {

        Product product = new Product();

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setCategory(request.category());
        product.setActive(true);

        Product savedProduct = productRepository.save(product);

        return mapToResponse(savedProduct);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(
            String keyword,
            String category,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sortBy,
            String direction) {

        // 1. Validate pagination
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        // 2. Validate price range
        if (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot be negative"
            );
        }

        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Maximum price cannot be negative"
            );
        }

        if (minPrice != null
                && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {

            throw new IllegalArgumentException(
                    "Minimum price cannot be greater than maximum price"
            );
        }

        // 3. Validate sorting direction
        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Direction must be ASC or DESC"
            );
        }

        // 4. Validate sorting field
        List<String> allowedFields = List.of(
                "id",
                "name",
                "price",
                "category",
                "createdAt"
        );

        if (!allowedFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sorting field: " + sortBy
            );
        }

        // 5. Create pageable and sorting configuration
        Sort sort = Sort.by(sortDirection, sortBy)
                .and(Sort.by(Sort.Direction.ASC, "id"));

        Pageable pageable = PageRequest.of(
                page,
                size,
                sort
        );

        // 6. Build dynamic search conditions
        Specification<Product> specification =
                ProductSpecification.searchProducts(
                        keyword,
                        category,
                        minPrice,
                        maxPrice
                );

        // 7. Execute database query
        Page<Product> productPage =
                productRepository.findAll(
                        specification,
                        pageable
                );

        // 8. Convert entities into response DTOs
        return productPage.map(this::mapToResponse);
    }


    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {

        Product product = findProductOrThrow(id);

        return mapToResponse(product);
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        Product product = findProductOrThrow(id);

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setCategory(request.category());

        Product updatedProduct = productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id) {

        Product product = findProductOrThrow(id);

        productRepository.delete(product);
    }

    private Product findProductOrThrow(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Override
    @Transactional
    public void reserveStock(Long productId, Integer quantity) {

        // Validate quantity
        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException(
                    "Quantity must be at least 1"
            );
        }

        // Execute atomic stock update
        int updatedRows =
                productRepository.reserveStockIfAvailable(
                        productId,
                        quantity
                );

        // No row updated
        if (updatedRows == 0) {

            // Check whether product exists
            boolean productExists =
                    productRepository.existsById(productId);

            if (!productExists) {
                throw new ProductNotFoundException(productId);
            }

            throw new InsufficientStockException(productId);
        }
    }

    @Override
    @Transactional
    public void releaseStock(Long productId, Integer quantity) {

        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException(
                    "Quantity must be at least 1"
            );
        }

        int updatedRows =
                productRepository.releaseStock(productId, quantity);

        if (updatedRows == 0) {
            throw new ProductNotFoundException(productId);
        }
    }


    private ProductResponse mapToResponse(Product product) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getCategory(),
                product.getActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
