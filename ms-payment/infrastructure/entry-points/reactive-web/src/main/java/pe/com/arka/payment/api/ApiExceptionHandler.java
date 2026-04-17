package pe.com.arka.payment.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.com.arka.payment.api.dto.ApiErrorResponse;
import pe.com.arka.payment.model.payment.exceptions.InvalidPaymentException;
import pe.com.arka.payment.model.payment.exceptions.PaymentNotFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidPaymentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleInvalidPayment(InvalidPaymentException exception) {
        return new ApiErrorResponse("INVALID_PAYMENT", exception.getMessage());
    }

    @ExceptionHandler(PaymentNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorResponse handlePaymentNotFound(PaymentNotFoundException exception) {
        return new ApiErrorResponse("PAYMENT_NOT_FOUND", exception.getMessage());
    }
}
