package pe.com.arka.inventory.model.inventory.events;

import java.time.Instant;

public record StockReservedEvent(
        String orderId,
        Instant occurredAt
) {
}
