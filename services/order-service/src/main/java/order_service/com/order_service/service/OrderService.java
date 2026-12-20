package order_service.com.order_service.service;

import order_service.com.order_service.dto.CreateOrderRequest;
import order_service.com.order_service.dto.OrderResponse;

public interface OrderService {

    OrderResponse createOrder(CreateOrderRequest request);

    OrderResponse getOrderById(Long orderId);
    OrderResponse cancelOrder(Long orderId);
    OrderResponse confirmOrder(Long orderId);
}