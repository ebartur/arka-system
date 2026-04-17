package pe.com.arka.orders.model.order.events;

import java.math.BigDecimal;

public record OrderCreatedItemEvent(
        String productId,
        String sku,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}