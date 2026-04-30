package pe.com.arka.payment.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Respuesta estandar de error de la API")
public record ApiErrorResponse(
        @Schema(example = "INVALID_PAYMENT")
        String code,
        @Schema(example = "El monto debe ser mayor a cero")
        String message,
        @Schema(example = "2026-04-30T15:40:00Z")
        Instant timestamp,
        @Schema(example = "/api/v1/payment/charges")
        String path
) {
}
