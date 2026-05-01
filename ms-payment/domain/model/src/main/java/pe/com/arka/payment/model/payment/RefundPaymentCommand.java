package pe.com.arka.payment.model.payment;

public record RefundPaymentCommand(
        String reference,
        String reason
) {
}
