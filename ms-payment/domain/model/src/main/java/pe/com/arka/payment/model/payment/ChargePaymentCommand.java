package pe.com.arka.payment.model.payment;

import java.math.BigDecimal;

public record ChargePaymentCommand(
        String reference,
        String customerEmail,
        BigDecimal amount,
        String paymentMethod,
        String paymentToken
) {
}
