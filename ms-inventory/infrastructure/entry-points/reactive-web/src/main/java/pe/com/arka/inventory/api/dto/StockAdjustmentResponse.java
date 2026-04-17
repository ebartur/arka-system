package pe.com.arka.inventory.api.dto;

import pe.com.arka.inventory.model.inventory.StockAdjustmentResult;
import pe.com.arka.inventory.model.inventory.StockMovementType;

import java.time.Instant;

public record StockAdjustmentResponse(
        String productId,
        String sku,
        String productName,
        int previousStock,
        int currentStock,
        int minimumThreshold,
        boolean lowStock,
        boolean lowStockAlertTriggered,
        int delta,
        String reason,
        String reference,
        StockMovementType movementType,
        Instant occurredAt
) {
    public static StockAdjustmentResponse fromDomain(StockAdjustmentResult result) {
        return new StockAdjustmentResponse(
                result.productId(),
                result.sku(),
                result.productName(),
                result.previousStock(),
                result.currentStock(),
                result.minimumThreshold(),
                result.lowStock(),
                result.lowStockAlertTriggered(),
                result.delta(),
                result.reason(),
                result.reference(),
                result.movementType(),
                result.occurredAt()
        );
    }
}
