package pe.com.arka.payment.usecase.payment;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.payment.model.payment.ChargePaymentCommand;
import pe.com.arka.payment.model.payment.Payment;
import pe.com.arka.payment.model.payment.PaymentProcessorResult;
import pe.com.arka.payment.model.payment.PaymentStatus;
import pe.com.arka.payment.model.payment.exceptions.InvalidPaymentException;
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
class ChargePaymentUseCaseTest {

    @InjectMocks
    private ChargePaymentUseCase useCase;

    @Mock
    private PaymentGateway paymentGateway;

    @Mock
    private PaymentProcessorGateway paymentProcessorGateway;

    @Test
    void shouldReturnExistingPaymentWithoutChargingAgain() {
        ChargePaymentCommand command = validCommand();
        Payment existing = payment(PaymentStatus.APPROVED);

        when(paymentGateway.findByReference("REF-1")).thenReturn(Mono.just(existing));

        StepVerifier.create(useCase.execute(command))
                .expectNext(existing)
                .verifyComplete();

        verify(paymentProcessorGateway, never()).charge(command);
    }

    @Test
    void shouldProcessAndPersistNewPayment() {
        ChargePaymentCommand command = validCommand();
        PaymentProcessorResult processorResult = new PaymentProcessorResult(
                PaymentStatus.APPROVED,
                "SIMULATED_PAYMENT_APPROVED",
                "****visa",
                Instant.parse("2026-04-30T10:00:00Z")
        );

        when(paymentGateway.findByReference("REF-1")).thenReturn(Mono.empty());
        when(paymentProcessorGateway.charge(command)).thenReturn(Mono.just(processorResult));
        when(paymentGateway.save(org.mockito.ArgumentMatchers.any(Payment.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute(command))
                .assertNext(payment -> {
                    assertThat(payment.reference()).isEqualTo("REF-1");
                    assertThat(payment.amount()).isEqualByComparingTo("10.13");
                    assertThat(payment.status()).isEqualTo(PaymentStatus.APPROVED);
                    assertThat(payment.paymentTokenMasked()).isEqualTo("****visa");
                })
                .verifyComplete();

        ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
        verify(paymentGateway).save(paymentCaptor.capture());
        assertThat(paymentCaptor.getValue().providerResponse()).isEqualTo("SIMULATED_PAYMENT_APPROVED");
    }

    @Test
    void shouldRejectInvalidPayment() {
        assertThatThrownBy(() -> useCase.execute(new ChargePaymentCommand(
                "REF-1",
                "tester@arka.com",
                BigDecimal.ZERO,
                "CARD",
                "tok"
        )))
                .isInstanceOf(InvalidPaymentException.class)
                .hasMessage("El amount debe ser mayor que cero");
    }

    private ChargePaymentCommand validCommand() {
        return new ChargePaymentCommand(
                "REF-1",
                "tester@arka.com",
                new BigDecimal("10.125"),
                "CARD",
                "tok_visa"
        );
    }

    private Payment payment(PaymentStatus status) {
        return new Payment(
                "pay-1",
                "REF-1",
                "tester@arka.com",
                new BigDecimal("10.13"),
                status,
                "CARD",
                "****visa",
                "SIMULATED_PAYMENT_APPROVED",
                null,
                Instant.parse("2026-04-30T10:00:00Z"),
                null
        );
    }
}
