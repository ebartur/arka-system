package pe.com.arka.inventory.model.inventory;

import java.time.Instant;

public record StockAdjustmentResult(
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
}
