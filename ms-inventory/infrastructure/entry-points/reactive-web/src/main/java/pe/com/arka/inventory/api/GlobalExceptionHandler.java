package pe.com.arka.inventory.api;

import pe.com.arka.inventory.api.dto.ApiErrorResponse;
import pe.com.arka.inventory.model.inventory.exceptions.DomainException;
import pe.com.arka.inventory.model.inventory.exceptions.ErrorCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ApiErrorResponse> handleDomainException(
            DomainException exception,
            ServerHttpRequest request
    ) {
        return buildResponse(toHttpStatus(exception.getCategory()), exception.getCode(), exception.getMessage(), request);
    }

    @ExceptionHandler({WebExchangeBindException.class, ServerWebInputException.class})
    public ResponseEntity<ApiErrorResponse> handleInvalidRequest(Exception exception, ServerHttpRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "La solicitud no tiene un formato valido", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedError(Exception exception, ServerHttpRequest request) {
        log.error("Unexpected inventory API error at {}", request.getPath().value(), exception);
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR",
                "Ocurrio un error inesperado",
                request
        );
    }

    private ResponseEntity<ApiErrorResponse> buildResponse(
            HttpStatus status,
            String code,
            String message,
            ServerHttpRequest request
    ) {
        return ResponseEntity.status(status)
                .contentType(new MediaType(MediaType.APPLICATION_JSON, StandardCharsets.UTF_8))
                .body(new ApiErrorResponse(code, message, Instant.now(), request.getPath().value()));
    }

    private HttpStatus toHttpStatus(ErrorCategory category) {
        return switch (category) {
            case VALIDATION -> HttpStatus.BAD_REQUEST;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case TECHNICAL -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
