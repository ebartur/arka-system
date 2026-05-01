package pe.com.arka.inventory.model.inventory.exceptions;

public class InsufficientStockException extends DomainException {
    public InsufficientStockException(String productId, int attemptedDelta) {
        super(
                "INSUFFICIENT_STOCK",
                ErrorCategory.CONFLICT,
                "Stock insuficiente para el producto %s con delta %s".formatted(productId, attemptedDelta)
        );
    }
}
