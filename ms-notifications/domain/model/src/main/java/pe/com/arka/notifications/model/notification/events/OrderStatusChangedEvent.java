package pe.com.arka.notifications.model.notification.events;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderStatusChangedEvent(
        String orderId,
        String customerId,
        String customerEmail,
        String reference,
        BigDecimal totalAmount,
        String status,
        String reason,
        Instant occurredAt
) {
}
