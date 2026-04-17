package pe.com.arka.inventory.model.inventory.events;

import java.time.Instant;

public record InventoryStockAdjustedEvent(
        String productId,
        String sku,
        int previousStock,
        int currentStock,
        int delta,
        String reason,
        String reference,
        Instant occurredAt
) {
}
