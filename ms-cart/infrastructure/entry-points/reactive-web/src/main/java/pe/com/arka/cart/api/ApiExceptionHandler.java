package pe.com.arka.cart.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.com.arka.cart.api.dto.ApiErrorResponse;
import pe.com.arka.cart.model.cart.exceptions.CartNotFoundException;
import pe.com.arka.cart.model.cart.exceptions.InvalidCartException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidCartException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleInvalidCart(InvalidCartException exception) {
        return new ApiErrorResponse("INVALID_CART", exception.getMessage());
    }

    @ExceptionHandler(CartNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorResponse handleCartNotFound(CartNotFoundException exception) {
        return new ApiErrorResponse("CART_NOT_FOUND", exception.getMessage());
    }
}
