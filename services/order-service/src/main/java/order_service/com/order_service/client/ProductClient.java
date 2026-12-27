package order_service.com.order_service.client;

import com.ecommerce.product_service.dto.ProductResponse;
import order_service.com.order_service.exception.ProductServiceException;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

@Component
public class ProductClient {

    private final RestClient restClient;

    public ProductClient(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    // NEW METHOD: Retrieve product details from Product Service.
    public ProductResponse getProduct(Long productId) {

        return restClient.get()
                .uri(
                        "http://product-service/api/v1/products/{id}",
                        productId
                )
                .retrieve()
                .body(ProductResponse.class);
    }

    public void reserveStock(Long productId, Integer quantity) {
        callStockApi(productId, quantity, "reserve");
    }

    public void releaseStock(Long productId, Integer quantity) {
        callStockApi(productId, quantity, "release");
    }

    private void callStockApi(
            Long productId,
            Integer quantity,
            String action) {

        try {
            restClient.post()
                    .uri(
                            "http://product-service/api/v1/products/{id}/stock/{action}",
                            productId,
                            action
                    )
                    .body(Map.of("quantity", quantity))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException ex) {

            throw new ProductServiceException(
                    ex.getStatusCode().value(),
                    "Product Service rejected the stock operation: "
                            + ex.getStatusText()
            );
        }
    }
}