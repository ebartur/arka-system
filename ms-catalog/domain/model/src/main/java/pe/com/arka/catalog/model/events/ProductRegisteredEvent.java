package pe.com.arka.catalog.model.events;

import java.math.BigDecimal;

public record ProductRegisteredEvent(
        String productId,
        String sku,
        String name,
        BigDecimal price,
        Integer stock
) {}
