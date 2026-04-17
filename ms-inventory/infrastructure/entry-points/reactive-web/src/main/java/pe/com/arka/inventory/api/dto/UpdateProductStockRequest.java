package pe.com.arka.inventory.api.dto;

import pe.com.arka.inventory.model.inventory.StockAdjustmentCommand;
import pe.com.arka.inventory.model.inventory.exceptions.InvalidStockAdjustmentException;

public record UpdateProductStockRequest(
        Integer delta,
        String reason,
        String reference
) {
    public StockAdjustmentCommand toCommand(String productId) {
        if (delta == null) {
            throw new InvalidStockAdjustmentException("El delta es obligatorio");
        }
        return new StockAdjustmentCommand(productId, delta, reason, reference);
    }
}
