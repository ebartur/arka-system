package pe.com.arka.inventory.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Respuesta estandar de error de la API")
public record ApiErrorResponse(
        @Schema(example = "INSUFFICIENT_STOCK")
        String code,
        @Schema(example = "Stock insuficiente para el producto prod-1 con delta -50")
        String message,
        @Schema(example = "2026-04-30T15:40:00Z")
        Instant timestamp,
        @Schema(example = "/api/v1/inventory/products/prod-1/stock")
        String path
) {
}
