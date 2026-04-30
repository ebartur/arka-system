package pe.com.arka.payment.model.payment.exceptions;

public class InvalidPaymentException extends DomainException {

    public InvalidPaymentException(String message) {
        super("INVALID_PAYMENT", ErrorCategory.VALIDATION, message);
    }
}
