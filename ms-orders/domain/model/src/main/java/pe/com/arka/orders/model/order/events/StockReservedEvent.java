package pe.com.arka.orders.model.order.events;

import java.time.Instant;

public record StockReservedEvent(
        String orderId,
        Instant occurredAt
) {
}