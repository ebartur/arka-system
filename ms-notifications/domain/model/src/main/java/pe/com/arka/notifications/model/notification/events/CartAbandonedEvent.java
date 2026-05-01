package pe.com.arka.notifications.model.notification.events;

import java.math.BigDecimal;
import java.time.Instant;

public record CartAbandonedEvent(
        String cartId,
        String customerId,
        String customerEmail,
        int itemCount,
        BigDecimal totalAmount,
        Instant occurredAt
) {
}
