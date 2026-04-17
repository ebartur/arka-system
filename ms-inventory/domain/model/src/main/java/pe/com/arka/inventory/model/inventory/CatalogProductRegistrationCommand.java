package pe.com.arka.inventory.model.inventory;

import java.math.BigDecimal;

public record CatalogProductRegistrationCommand(
        String productId,
        String sku,
        String name,
        BigDecimal price,
        Integer initialStock
) {
}
