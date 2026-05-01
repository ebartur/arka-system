package pe.com.arka.orders.model.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record Order(
        String id,
        String customerId,
        String customerEmail,
        String reference,
        OrderStatus status,
        BigDecimal totalAmount,
        List<OrderItem> items,
        Instant createdAt,
        Instant updatedAt
) {
}