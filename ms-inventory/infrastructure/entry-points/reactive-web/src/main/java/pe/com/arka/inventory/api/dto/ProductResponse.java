package pe.com.arka.inventory.api.dto;

import pe.com.arka.inventory.model.inventory.Product;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        String id,
        String sku,
        String name,
        BigDecimal price,
        int stock,
        int minimumThreshold,
        boolean alertSent,
        Instant createdAt,
        Instant updatedAt
) {
    public static ProductResponse fromDomain(Product product) {
        return new ProductResponse(
                product.id(),
                product.sku(),
                product.name(),
                product.price(),
                product.stock(),
                product.minimumThreshold(),
                product.alertSent(),
                product.createdAt(),
                product.updatedAt()
        );
    }
}
