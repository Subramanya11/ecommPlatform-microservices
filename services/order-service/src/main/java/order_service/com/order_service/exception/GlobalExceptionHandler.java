package order_service.com.order_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductServiceException.class)
    public ResponseEntity<Map<String, String>> handleProductError(
            ProductServiceException ex) {

        HttpStatus status;

        if (ex.getStatusCode() >= 400 &&
                ex.getStatusCode() < 500) {

            status = HttpStatus.valueOf(ex.getStatusCode());

        } else {
            status = HttpStatus.BAD_GATEWAY;
        }

        return ResponseEntity.status(status)
                .body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeError(
            RuntimeException ex) {

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", ex.getMessage()));
    }
}