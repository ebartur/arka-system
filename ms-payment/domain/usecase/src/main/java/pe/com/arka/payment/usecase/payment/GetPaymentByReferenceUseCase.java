package pe.com.arka.payment.usecase.payment;

import pe.com.arka.payment.model.payment.Payment;
import pe.com.arka.payment.model.payment.exceptions.InvalidPaymentException;
import pe.com.arka.payment.model.payment.exceptions.PaymentNotFoundException;
import pe.com.arka.payment.model.payment.gateways.PaymentGateway;
import reactor.core.publisher.Mono;

public class GetPaymentByReferenceUseCase {

    private final PaymentGateway paymentGateway;

    public GetPaymentByReferenceUseCase(PaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }

    public Mono<Payment> execute(String reference) {
        if (reference == null || reference.isBlank()) {
            throw new InvalidPaymentException("La referencia es obligatoria");
        }
        return paymentGateway.findByReference(reference)
                .switchIfEmpty(Mono.error(new PaymentNotFoundException(reference)));
    }
}
