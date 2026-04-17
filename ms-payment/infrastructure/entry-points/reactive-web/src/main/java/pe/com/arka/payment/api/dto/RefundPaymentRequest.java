package pe.com.arka.payment.api.dto;

import pe.com.arka.payment.model.payment.RefundPaymentCommand;

public record RefundPaymentRequest(
        String reference,
        String reason
) {
    public RefundPaymentCommand toCommand() {
        return new RefundPaymentCommand(reference, reason);
    }
}
