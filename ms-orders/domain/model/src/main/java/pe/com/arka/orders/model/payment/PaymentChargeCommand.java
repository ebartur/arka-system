package pe.com.arka.orders.model.payment;

import java.math.BigDecimal;

public record PaymentChargeCommand(
        String reference,
        String customerEmail,
        BigDecimal amount,
        String paymentMethod,
        String paymentToken
) {
}
