package pe.com.arka.payment.model.payment;

import java.time.Instant;

public record PaymentProcessorResult(
        PaymentStatus status,
        String providerResponse,
        String maskedToken,
        Instant processedAt
) {
}
