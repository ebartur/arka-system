package pe.com.arka.inventory.model.inventory.exceptions;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String productId, int attemptedDelta) {
        super("Stock insuficiente para el producto %s con delta %s".formatted(productId, attemptedDelta));
    }
}
