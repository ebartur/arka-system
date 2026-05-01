package pe.com.arka.orders.model.order;

import java.math.BigDecimal;

public record OrderItem(
        String id,
        String orderId,
        String productId,
        String sku,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}