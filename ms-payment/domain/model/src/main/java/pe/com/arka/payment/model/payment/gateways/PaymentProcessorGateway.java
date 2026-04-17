package pe.com.arka.payment.model.payment.gateways;

import pe.com.arka.payment.model.payment.ChargePaymentCommand;
import pe.com.arka.payment.model.payment.Payment;
import pe.com.arka.payment.model.payment.PaymentProcessorResult;
import reactor.core.publisher.Mono;

public interface PaymentProcessorGateway {
    Mono<PaymentProcessorResult> charge(ChargePaymentCommand command);
    Mono<PaymentProcessorResult> refund(Payment payment, String reason);
}
