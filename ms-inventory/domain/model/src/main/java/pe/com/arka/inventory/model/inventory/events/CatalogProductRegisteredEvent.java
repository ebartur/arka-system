package pe.com.arka.inventory.model.inventory.events;

import java.math.BigDecimal;

public record CatalogProductRegisteredEvent(
        String productId,
        String sku,
        String name,
        BigDecimal price,
        Integer stock
) {
}
