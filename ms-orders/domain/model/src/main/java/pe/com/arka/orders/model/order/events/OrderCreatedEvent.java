package pe.com.arka.orders.model.order.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderCreatedEvent(
        String orderId,
        String customerId,
        String customerEmail,
        String reference,
        BigDecimal totalAmount,
        List<OrderCreatedItemEvent> items,
        Instant occurredAt
) {
}