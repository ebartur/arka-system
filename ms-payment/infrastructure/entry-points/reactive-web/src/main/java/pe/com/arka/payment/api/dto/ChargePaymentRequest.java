package pe.com.arka.payment.api.dto;

import pe.com.arka.payment.model.payment.ChargePaymentCommand;

import java.math.BigDecimal;

public record ChargePaymentRequest(
        String reference,
        String customerEmail,
        BigDecimal amount,
        String paymentMethod,
        String paymentToken
) {
    public ChargePaymentCommand toCommand() {
        return new ChargePaymentCommand(reference, customerEmail, amount, paymentMethod, paymentToken);
    }
}
