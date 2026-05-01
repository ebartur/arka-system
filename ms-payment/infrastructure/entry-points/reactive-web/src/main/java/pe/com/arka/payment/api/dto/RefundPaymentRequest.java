package pe.com.arka.payment.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.arka.payment.model.payment.RefundPaymentCommand;

@Schema(description = "Solicitud de refund")
public record RefundPaymentRequest(
        @Schema(example = "INTEGRAL-RF-1776981210")
        String reference,
        @Schema(example = "INSUFFICIENT_STOCK")
        String reason
) {
    public RefundPaymentCommand toCommand() {
        return new RefundPaymentCommand(reference, reason);
    }
}
