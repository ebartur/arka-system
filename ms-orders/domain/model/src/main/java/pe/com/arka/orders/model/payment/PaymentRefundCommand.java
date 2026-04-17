package pe.com.arka.orders.model.payment;

public record PaymentRefundCommand(
        String reference,
        String reason
) {
}
