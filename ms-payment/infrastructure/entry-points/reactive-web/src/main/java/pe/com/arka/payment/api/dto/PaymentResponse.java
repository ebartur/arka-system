package pe.com.arka.payment.api.dto;

import pe.com.arka.payment.model.payment.Payment;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        String paymentId,
        String reference,
        String customerEmail,
        BigDecimal amount,
        String status,
        String paymentMethod,
        String paymentTokenMasked,
        String providerResponse,
        String reason,
        Instant processedAt,
        Instant refundedAt
) {
    public static PaymentResponse fromDomain(Payment payment) {
        return new PaymentResponse(
                payment.id(),
                payment.reference(),
                payment.customerEmail(),
                payment.amount(),
                payment.status().name(),
                payment.paymentMethod(),
                payment.paymentTokenMasked(),
                payment.providerResponse(),
                payment.reason(),
                payment.processedAt(),
                payment.refundedAt()
        );
    }
}
