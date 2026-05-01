package pe.com.arka.payment.usecase.payment;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.payment.model.payment.Payment;
import pe.com.arka.payment.model.payment.PaymentProcessorResult;
import pe.com.arka.payment.model.payment.PaymentStatus;
import pe.com.arka.payment.model.payment.RefundPaymentCommand;
import pe.com.arka.payment.model.payment.exceptions.InvalidPaymentException;
import pe.com.arka.payment.model.payment.exceptions.PaymentNotFoundException;
import pe.com.arka.payment.model.payment.gateways.PaymentGateway;
import pe.com.arka.payment.model.payment.gateways.PaymentProcessorGateway;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefundPaymentUseCaseTest {

    @InjectMocks
    private RefundPaymentUseCase useCase;

    @Mock
    private PaymentGateway paymentGateway;

    @Mock
    private PaymentProcessorGateway paymentProcessorGateway;

    @Test
    void shouldRefundApprovedPaymentAndPersistIt() {
        RefundPaymentCommand command = new RefundPaymentCommand("REF-1", "INSUFFICIENT_STOCK");
        Payment approvedPayment = payment(PaymentStatus.APPROVED);
        PaymentProcessorResult refundResult = new PaymentProcessorResult(
                PaymentStatus.REFUNDED,
                "SIMULATED_REFUND_OK",
                "****visa",
                Instant.parse("2026-04-30T10:05:00Z")
        );

        when(paymentGateway.findByReference("REF-1")).thenReturn(Mono.just(approvedPayment));
        when(paymentProcessorGateway.refund(approvedPayment, "INSUFFICIENT_STOCK")).thenReturn(Mono.just(refundResult));
        when(paymentGateway.save(org.mockito.ArgumentMatchers.any(Payment.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute(command))
                .assertNext(payment -> {
                    assertThat(payment.status()).isEqualTo(PaymentStatus.REFUNDED);
                    assertThat(payment.providerResponse()).isEqualTo("SIMULATED_REFUND_OK");
                    assertThat(payment.reason()).isEqualTo("INSUFFICIENT_STOCK");
                    assertThat(payment.refundedAt()).isEqualTo(Instant.parse("2026-04-30T10:05:00Z"));
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnAlreadyRefundedPaymentWithoutCallingProcessor() {
        Payment refundedPayment = payment(PaymentStatus.REFUNDED);

        when(paymentGateway.findByReference("REF-1")).thenReturn(Mono.just(refundedPayment));

        StepVerifier.create(useCase.execute(new RefundPaymentCommand("REF-1", "INSUFFICIENT_STOCK")))
                .expectNext(refundedPayment)
                .verifyComplete();

        verify(paymentProcessorGateway, never()).refund(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void shouldRejectRefundWhenPaymentWasNotApproved() {
        when(paymentGateway.findByReference("REF-1")).thenReturn(Mono.just(payment(PaymentStatus.REJECTED)));

        StepVerifier.create(useCase.execute(new RefundPaymentCommand("REF-1", "INSUFFICIENT_STOCK")))
                .expectError(InvalidPaymentException.class)
                .verify();
    }

    @Test
    void shouldFailWhenPaymentDoesNotExist() {
        when(paymentGateway.findByReference("REF-1")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute(new RefundPaymentCommand("REF-1", "INSUFFICIENT_STOCK")))
                .expectError(PaymentNotFoundException.class)
                .verify();
    }

    @Test
    void shouldRejectBlankReference() {
        assertThatThrownBy(() -> useCase.execute(new RefundPaymentCommand(" ", "INSUFFICIENT_STOCK")))
                .isInstanceOf(InvalidPaymentException.class)
                .hasMessage("La referencia es obligatoria para revertir un pago");
    }

    private Payment payment(PaymentStatus status) {
        return new Payment(
                "pay-1",
                "REF-1",
                "tester@arka.com",
                new BigDecimal("10.00"),
                status,
                "CARD",
                "****visa",
                "SIMULATED_PAYMENT_APPROVED",
                null,
                Instant.parse("2026-04-30T10:00:00Z"),
                status == PaymentStatus.REFUNDED ? Instant.parse("2026-04-30T10:05:00Z") : null
        );
    }
}
