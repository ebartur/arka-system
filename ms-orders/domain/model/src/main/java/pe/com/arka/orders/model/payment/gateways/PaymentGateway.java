package pe.com.arka.orders.model.payment.gateways;

import pe.com.arka.orders.model.payment.PaymentChargeCommand;
import pe.com.arka.orders.model.payment.PaymentRefundCommand;
import pe.com.arka.orders.model.payment.PaymentResult;
import reactor.core.publisher.Mono;

public interface PaymentGateway {
    Mono<PaymentResult> charge(PaymentChargeCommand command);
    Mono<PaymentResult> refund(PaymentRefundCommand command);
}
