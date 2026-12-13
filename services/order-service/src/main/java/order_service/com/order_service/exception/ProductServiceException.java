package order_service.com.order_service.exception;

public class ProductServiceException extends RuntimeException {

    private final int statusCode;

    public ProductServiceException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}