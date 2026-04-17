package pe.com.arka.orders.payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import pe.com.arka.orders.model.payment.PaymentChargeCommand;
import pe.com.arka.orders.model.payment.PaymentRefundCommand;
import pe.com.arka.orders.model.payment.PaymentResult;
import pe.com.arka.orders.model.payment.PaymentStatus;
import pe.com.arka.orders.model.payment.gateways.PaymentGateway;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

@Component
public class ReactivePaymentGateway implements PaymentGateway {

    private final WebClient webClient;
    private final Duration timeout;

    public ReactivePaymentGateway(
            @Value("${payments.base-url:http://localhost:8087}") String baseUrl,
            @Value("${payments.timeout-ms:5000}") long timeoutMs
    ) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
        this.timeout = Duration.ofMillis(timeoutMs);
    }

    @Override
    public Mono<PaymentResult> charge(PaymentChargeCommand command) {
        return webClient.post()
                .uri("/api/v1/payment/charges")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new ChargePaymentRequest(
                        command.reference(),
                        command.customerEmail(),
                        command.amount(),
                        command.paymentMethod(),
                        command.paymentToken()
                ))
                .retrieve()
                .bodyToMono(PaymentResponse.class)
                .map(PaymentResponse::toDomain)
                .timeout(timeout)
                .retryWhen(Retry.fixedDelay(2, Duration.ofMillis(200)));
    }

    @Override
    public Mono<PaymentResult> refund(PaymentRefundCommand command) {
        return webClient.post()
                .uri("/api/v1/payment/refunds")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new RefundPaymentRequest(command.reference(), command.reason()))
                .retrieve()
                .bodyToMono(PaymentResponse.class)
                .map(PaymentResponse::toDomain)
                .timeout(timeout)
                .retryWhen(Retry.fixedDelay(2, Duration.ofMillis(200)));
    }

    private record ChargePaymentRequest(
            String reference,
            String customerEmail,
            java.math.BigDecimal amount,
            String paymentMethod,
            String paymentToken
    ) {
    }

    private record RefundPaymentRequest(
            String reference,
            String reason
    ) {
    }

    private record PaymentResponse(
            String paymentId,
            String reference,
            String status,
            String providerResponse
    ) {
        private PaymentResult toDomain() {
            return new PaymentResult(paymentId, reference, PaymentStatus.valueOf(status), providerResponse);
        }
    }
}
