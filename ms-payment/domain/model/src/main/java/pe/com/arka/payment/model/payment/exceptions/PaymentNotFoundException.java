package pe.com.arka.payment.model.payment.exceptions;

public class PaymentNotFoundException extends RuntimeException {

    public PaymentNotFoundException(String reference) {
        super("No existe un pago para la referencia " + reference);
    }
}
