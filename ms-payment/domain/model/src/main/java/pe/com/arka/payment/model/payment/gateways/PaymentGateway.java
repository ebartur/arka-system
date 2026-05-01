package pe.com.arka.payment.model.payment.gateways;

import pe.com.arka.payment.model.payment.Payment;
import reactor.core.publisher.Mono;

public interface PaymentGateway {
    Mono<Payment> save(Payment payment);
    Mono<Payment> findByReference(String reference);
}
