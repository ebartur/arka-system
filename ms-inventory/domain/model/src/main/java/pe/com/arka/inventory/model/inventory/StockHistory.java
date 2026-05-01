package pe.com.arka.inventory.model.inventory;

import java.time.Instant;

public record StockHistory(
        String id,
        String productId,
        int delta,
        int previousStock,
        int newStock,
        String reason,
        String reference,
        Instant occurredAt
) {
}
