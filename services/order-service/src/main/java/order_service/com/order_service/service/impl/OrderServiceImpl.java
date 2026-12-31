package order_service.com.order_service.service.impl;

import order_service.com.order_service.client.ProductClient;
import order_service.com.order_service.dto.CreateOrderRequest;
import order_service.com.order_service.dto.OrderResponse;
import order_service.com.order_service.dto.ProductDetailsResponse;
import java.math.BigDecimal;
import order_service.com.order_service.entity.CustomerOrder;
import order_service.com.order_service.entity.OrderStatus;
import order_service.com.order_service.exception.ProductServiceException;
import order_service.com.order_service.repository.OrderRepository;
import order_service.com.order_service.service.OrderService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log =
            LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            ProductClient productClient) {

        this.orderRepository = orderRepository;
        this.productClient = productClient;
    }

    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {

        // Step 1: Retrieve product details from Product Service.
        ProductDetailsResponse product =
                productClient.getProduct(request.productId());

        // Step 2: Validate product availability.
        if (!Boolean.TRUE.equals(product.active())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product is not active"
            );
        }

        // Step 3: Validate product price.
        if (product.price() == null ||
                product.price().compareTo(BigDecimal.ZERO) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product has an invalid price"
            );
        }

        // Step 4: Calculate total amount.
        BigDecimal unitPrice = product.price();

        BigDecimal totalAmount = unitPrice.multiply(
                BigDecimal.valueOf(request.quantity())
        );

        // Step 5: Reserve stock in Product Service.
        productClient.reserveStock(
                request.productId(),
                request.quantity()
        );

        try {

            // Step 6: Prepare order.
            CustomerOrder order = new CustomerOrder();

            order.setProductId(request.productId());
            order.setQuantity(request.quantity());
            order.setUnitPrice(unitPrice);
            order.setTotalAmount(totalAmount);
            order.setStatus(OrderStatus.PENDING_PAYMENT);

            // Step 7: Save order in Order DB.
            CustomerOrder savedOrder =
                    orderRepository.save(order);

            // Step 8: Return response.
            return mapToResponse(savedOrder);

        } catch (RuntimeException ex) {

            // Step 9: Release reserved stock if order saving fails.
            try {

                productClient.releaseStock(
                        request.productId(),
                        request.quantity()
                );

            } catch (RuntimeException compensationError) {

                log.error(
                        "Stock compensation failed for product {}. " +
                                "Manual reconciliation may be required.",
                        request.productId(),
                        compensationError
                );

                ex.addSuppressed(compensationError);
            }

            throw ex;
        }
    }

    @Override
    public OrderResponse getOrderById(Long orderId) {

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found: " + orderId)
                );

        return mapToResponse(order);
    }
    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {

        // Step 1: Find order and lock its database row
        CustomerOrder order = orderRepository
                .findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found: " + orderId
                        )
                );

        // Step 2: Validate order status
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending payment orders can be cancelled"
            );
        }

        // Step 3: Restore inventory in Product Service
        productClient.releaseStock(
                order.getProductId(),
                order.getQuantity()
        );

        // Step 4: Update order status
        order.setStatus(OrderStatus.CANCELLED);

        // Step 5: Save updated order
        CustomerOrder updatedOrder =
                orderRepository.save(order);

        // Step 6: Return updated response
        return mapToResponse(updatedOrder);
    }
    @Override
    @Transactional
    public OrderResponse confirmOrder(Long orderId) {

        CustomerOrder order = orderRepository
                .findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found: " + orderId
                        )
                );

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending payment orders can be confirmed"
            );
        }

        order.setStatus(OrderStatus.CONFIRMED);

        CustomerOrder updatedOrder = orderRepository.save(order);

        return mapToResponse(updatedOrder);
    }

    private OrderResponse mapToResponse(CustomerOrder order) {

        return new OrderResponse(
                order.getId(),
                order.getProductId(),
                order.getQuantity(),
                order.getUnitPrice(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}