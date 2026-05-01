package pe.com.arka.payment.model.payment;

import java.math.BigDecimal;
import java.time.Instant;

public record Payment(
        String id,
        String reference,
        String customerEmail,
        BigDecimal amount,
        PaymentStatus status,
        String paymentMethod,
        String paymentTokenMasked,
        String providerResponse,
        String reason,
        Instant processedAt,
        Instant refundedAt
) {
}
