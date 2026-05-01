package pe.com.arka.cart.model.cart.exceptions;

public class InvalidCartException extends RuntimeException {

    public InvalidCartException(String message) {
        super(message);
    }
}
