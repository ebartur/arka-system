package pe.com.arka.inventory.model.inventory.events;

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
