package pe.com.arka.notifications.model.notification.events;

import java.time.Instant;

public record InventoryLowStockAlertEvent(
        String productId,
        String sku,
        String productName,
        int currentStock,
        int minimumThreshold,
        String triggerReason,
        String reference,
        Instant occurredAt
) {
}
