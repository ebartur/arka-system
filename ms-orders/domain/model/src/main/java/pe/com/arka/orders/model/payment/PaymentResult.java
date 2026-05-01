package pe.com.arka.orders.model.payment;

public record PaymentResult(
        String paymentId,
        String reference,
        PaymentStatus status,
        String providerResponse
) {
}
