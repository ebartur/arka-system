package pe.com.arka.catalog.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Respuesta estandar de error de la API")
public record ApiErrorResponse(
        @Schema(example = "PRODUCT_ALREADY_EXISTS")
        String code,
        @Schema(example = "Producto ya existe con sku=SKU-SMOKE-01")
        String message,
        @Schema(example = "2026-04-30T15:40:00Z")
        Instant timestamp,
        @Schema(example = "/api/v1/catalog/products")
        String path
) {
}
