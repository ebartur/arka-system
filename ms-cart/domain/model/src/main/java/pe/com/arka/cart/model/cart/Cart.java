package pe.com.arka.cart.model.cart;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record Cart(
        String id,
        String customerId,
        String customerEmail,
        CartStatus status,
        List<CartItem> items,
        BigDecimal totalAmount,
        Instant createdAt,
        Instant updatedAt,
        Instant expiresAt,
        Instant abandonedAt
) {
}
