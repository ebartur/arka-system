package pe.com.arka.payment.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.arka.payment.model.payment.Payment;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Estado de pago")
public record PaymentResponse(
        @Schema(example = "7840f090-29be-408d-ba67-8b978ec9cd83")
        String paymentId,
        @Schema(example = "INTEGRAL-RF-1776981210")
        String reference,
        @Schema(example = "tester@arka.com")
        String customerEmail,
        @Schema(example = "949050.00")
        BigDecimal amount,
        @Schema(example = "REFUNDED")
        String status,
        @Schema(example = "CARD")
        String paymentMethod,
        @Schema(example = "****ster")
        String paymentTokenMasked,
        @Schema(example = "SIMULATED_REFUND_OK")
        String providerResponse,
        @Schema(example = "INSUFFICIENT_STOCK")
        String reason,
        @Schema(example = "2026-04-23T11:53:29.703348Z")
        Instant processedAt,
        @Schema(example = "2026-04-23T16:53:31.494814Z")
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
