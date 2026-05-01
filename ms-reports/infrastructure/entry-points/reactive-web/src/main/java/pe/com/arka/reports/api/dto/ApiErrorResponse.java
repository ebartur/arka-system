package pe.com.arka.reports.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Respuesta estandar de error de la API")
public record ApiErrorResponse(
        @Schema(example = "INVALID_REPORT")
        String code,
        @Schema(example = "El parametro from debe tener formato YYYY-MM-DD")
        String message,
        @Schema(example = "2026-04-30T15:40:00Z")
        Instant timestamp,
        @Schema(example = "/api/v1/reports/sales/summary")
        String path
) {
}
