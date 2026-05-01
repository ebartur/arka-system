package pe.com.arka.orders.model.order.exceptions;

public class InvalidOrderException extends DomainException {

    public InvalidOrderException(String message) {
        super("INVALID_ORDER", ErrorCategory.VALIDATION, message);
    }
}
