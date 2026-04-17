package pe.com.arka.catalog.api.dto;

import pe.com.arka.catalog.model.product.Product;
import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        String id,
        String sku,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        Instant createdAt
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId(), p.getSku(), p.getName(), p.getDescription(), p.getPrice(), p.getStock(), p.getCreatedAt()
        );
    }
}
