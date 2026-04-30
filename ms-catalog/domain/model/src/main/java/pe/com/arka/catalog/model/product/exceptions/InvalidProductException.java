package pe.com.arka.catalog.model.product.exceptions;

public class InvalidProductException extends DomainException {

    public InvalidProductException(String message) {
        super("INVALID_PRODUCT", ErrorCategory.VALIDATION, message);
    }
}
