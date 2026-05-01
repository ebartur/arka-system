package pe.com.arka.orders.model.order;

import java.math.BigDecimal;

public record CreateOrderItemCommand(
        String productId,
        String sku,
        String productName,
        int quantity,
        BigDecimal unitPrice
) {
}