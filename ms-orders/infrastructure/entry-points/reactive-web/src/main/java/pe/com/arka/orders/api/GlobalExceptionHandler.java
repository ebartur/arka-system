package pe.com.arka.orders.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.com.arka.orders.api.dto.ApiErrorResponse;
import pe.com.arka.orders.model.order.exceptions.InvalidOrderException;
import pe.com.arka.orders.model.order.exceptions.InvalidOrderTransitionException;
import pe.com.arka.orders.model.order.exceptions.OrderNotFoundException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidOrderException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidOrder(InvalidOrderException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "INVALID_ORDER", exception.getMessage());
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleOrderNotFound(OrderNotFoundException exception) {
        return buildResponse(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler(InvalidOrderTransitionException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidTransition(InvalidOrderTransitionException exception) {
        return buildResponse(HttpStatus.CONFLICT, "INVALID_ORDER_TRANSITION", exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedError(Exception exception) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", exception.getMessage());
    }

    private ResponseEntity<ApiErrorResponse> buildResponse(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status)
                .contentType(new MediaType(MediaType.APPLICATION_JSON, StandardCharsets.UTF_8))
                .body(new ApiErrorResponse(code, message, Instant.now()));
    }
}