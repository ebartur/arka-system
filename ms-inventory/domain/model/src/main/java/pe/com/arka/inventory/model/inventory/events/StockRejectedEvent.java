package pe.com.arka.inventory.model.inventory.events;

import java.time.Instant;

public record StockRejectedEvent(
        String orderId,
        String reason,
        Instant occurredAt
) {
}
