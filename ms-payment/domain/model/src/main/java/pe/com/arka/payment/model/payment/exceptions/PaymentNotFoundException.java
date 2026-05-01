package pe.com.arka.payment.model.payment.exceptions;

public class PaymentNotFoundException extends DomainException {

    public PaymentNotFoundException(String reference) {
        super("PAYMENT_NOT_FOUND", ErrorCategory.NOT_FOUND, "No existe un pago para la referencia " + reference);
    }
}
