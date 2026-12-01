package com.ecommerce.product_service.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(Long productId) {
        super("Insufficient stock for product ID: " + productId);
    }
}