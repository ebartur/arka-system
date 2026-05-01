package pe.com.arka.payment.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.arka.payment.model.payment.ChargePaymentCommand;

import java.math.BigDecimal;

@Schema(description = "Solicitud de cobro")
public record ChargePaymentRequest(
        @Schema(example = "INTEGRAL-OK-1776980408")
        String reference,
        @Schema(example = "tester@arka.com")
        String customerEmail,
        @Schema(example = "950.00")
        BigDecimal amount,
        @Schema(example = "CARD")
        String paymentMethod,
        @Schema(example = "tok_visa")
        String paymentToken
) {
    public ChargePaymentCommand toCommand() {
        return new ChargePaymentCommand(reference, customerEmail, amount, paymentMethod, paymentToken);
    }
}
