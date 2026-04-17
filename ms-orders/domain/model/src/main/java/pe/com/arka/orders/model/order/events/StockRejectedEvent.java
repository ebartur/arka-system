package pe.com.arka.orders.model.order.events;

import java.time.Instant;

public record StockRejectedEvent(
        String orderId,
        String reason,
        Instant occurredAt
) {
}