package pe.com.arka.orders.model.order.events;

import pe.com.arka.orders.model.order.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderStatusChangedEvent(
        String orderId,
        String customerId,
        String customerEmail,
        String reference,
        BigDecimal totalAmount,
        OrderStatus status,
        String reason,
        Instant occurredAt
) {
}
