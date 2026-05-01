package pe.com.arka.orders.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Respuesta estandar de error de la API")
public record ApiErrorResponse(
        @Schema(example = "INVALID_ORDER")
        String code,
        @Schema(example = "El cuerpo de la solicitud es obligatorio")
        String message,
        @Schema(example = "2026-04-30T15:40:00Z")
        Instant timestamp,
        @Schema(example = "/api/v1/orders")
        String path
) {
}
