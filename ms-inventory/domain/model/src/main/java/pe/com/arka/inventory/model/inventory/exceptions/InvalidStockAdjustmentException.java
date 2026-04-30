package pe.com.arka.inventory.model.inventory.exceptions;

public class InvalidStockAdjustmentException extends DomainException {
    public InvalidStockAdjustmentException(String message) {
        super("INVALID_STOCK_ADJUSTMENT", ErrorCategory.VALIDATION, message);
    }
}
