package com.ecommerce.payment_service.client;

import com.ecommerce.payment_service.dto.OrderDetailsResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OrderClient {

    private final RestClient restClient;

    public OrderClient(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public OrderDetailsResponse getOrder(Long orderId) {

        return restClient.get()
                .uri(
                        "http://order-service/api/v1/orders/{orderId}",
                        orderId
                )
                .retrieve()
                .body(OrderDetailsResponse.class);
    }
}