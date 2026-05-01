package pe.com.arka.catalog.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.arka.catalog.model.product.Product;
import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Producto creado en catalog")
public record ProductResponse(
        @Schema(example = "1537b693-d274-4385-b6c1-7c6cb16c9aaf")
        String id,
        @Schema(example = "SKU-SMOKE-01")
        String sku,
        @Schema(example = "ProductoName01")
        String name,
        @Schema(example = "Producto creado por gateway para el smoke final")
        String description,
        @Schema(example = "950.00")
        BigDecimal price,
        @Schema(example = "25")
        Integer stock,
        @Schema(example = "2026-04-23T21:27:35.108261400Z")
        Instant createdAt
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId(), p.getSku(), p.getName(), p.getDescription(), p.getPrice(), p.getStock(), p.getCreatedAt()
        );
    }
}
