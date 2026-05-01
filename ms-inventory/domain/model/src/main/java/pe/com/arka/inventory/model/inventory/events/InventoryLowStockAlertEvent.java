package pe.com.arka.inventory.model.inventory.events;

import pe.com.arka.inventory.model.inventory.LowStockTriggerReason;

import java.time.Instant;

public record InventoryLowStockAlertEvent(
        String productId,
        String sku,
        String productName,
        int currentStock,
        int minimumThreshold,
        LowStockTriggerReason triggerReason,
        String reference,
        Instant occurredAt
) {
}
