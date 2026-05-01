package pe.com.arka.cart.model.cart;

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
