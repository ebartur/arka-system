package pe.com.arka.payment.r2dbc.payment;

import org.springframework.stereotype.Component;
import pe.com.arka.payment.model.payment.ChargePaymentCommand;
import pe.com.arka.payment.model.payment.Payment;
import pe.com.arka.payment.model.payment.PaymentProcessorResult;
import pe.com.arka.payment.model.payment.PaymentStatus;
import pe.com.arka.payment.model.payment.gateways.PaymentProcessorGateway;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;

@Component
public class SimulatedPaymentProcessorAdapter implements PaymentProcessorGateway {

    @Override
    public Mono<PaymentProcessorResult> charge(ChargePaymentCommand command) {
        String token = command.paymentToken().trim().toLowerCase();
        Mono<PaymentProcessorResult> decision = Mono.fromSupplier(() -> {
            Instant processedAt = Instant.now();
            if (token.startsWith("tok_fail")) {
                return new PaymentProcessorResult(
                        PaymentStatus.REJECTED,
                        "SIMULATED_PAYMENT_REJECTED",
                        maskToken(command.paymentToken()),
                        processedAt
                );
            }
            return new PaymentProcessorResult(
                    PaymentStatus.APPROVED,
                    "SIMULATED_PAYMENT_APPROVED",
                    maskToken(command.paymentToken()),
                    processedAt
            );
        });

        if (token.startsWith("tok_slow")) {
            return decision.delayElement(Duration.ofSeconds(3));
        }
        return decision;
    }

    @Override
    public Mono<PaymentProcessorResult> refund(Payment payment, String reason) {
        return Mono.fromSupplier(() -> new PaymentProcessorResult(
                PaymentStatus.REFUNDED,
                "SIMULATED_REFUND_OK",
                payment.paymentTokenMasked(),
                Instant.now()
        ));
    }

    private String maskToken(String token) {
        if (token == null || token.isBlank()) {
            return "****";
        }
        int visible = Math.min(4, token.length());
        return "****" + token.substring(token.length() - visible);
    }
}
