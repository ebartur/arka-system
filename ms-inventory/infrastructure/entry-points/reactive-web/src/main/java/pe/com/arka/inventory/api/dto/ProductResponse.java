package pe.com.arka.inventory.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.arka.inventory.model.inventory.Product;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Producto disponible en inventario")
public record ProductResponse(
        @Schema(example = "1537b693-d274-4385-b6c1-7c6cb16c9aaf")
        String id,
        @Schema(example = "SKU-SMOKE-01")
        String sku,
        @Schema(example = "ProductoName01")
        String name,
        @Schema(example = "950.00")
        BigDecimal price,
        @Schema(example = "24")
        int stock,
        @Schema(example = "10")
        int minimumThreshold,
        @Schema(example = "false")
        boolean alertSent,
        @Schema(example = "2026-04-23T21:27:35.326855Z")
        Instant createdAt,
        @Schema(example = "2026-04-23T21:40:09.425551Z")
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
