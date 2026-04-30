package pe.com.arka.payment.usecase.payment;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.payment.model.payment.Payment;
import pe.com.arka.payment.model.payment.PaymentStatus;
import pe.com.arka.payment.model.payment.exceptions.InvalidPaymentException;
import pe.com.arka.payment.model.payment.exceptions.PaymentNotFoundException;
import pe.com.arka.payment.model.payment.gateways.PaymentGateway;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetPaymentByReferenceUseCaseTest {

    @InjectMocks
    private GetPaymentByReferenceUseCase useCase;

    @Mock
    private PaymentGateway paymentGateway;

    @Test
    void shouldReturnPaymentByReference() {
        Payment payment = payment();
        when(paymentGateway.findByReference("REF-1")).thenReturn(Mono.just(payment));

        StepVerifier.create(useCase.execute("REF-1"))
                .expectNext(payment)
                .verifyComplete();
    }

    @Test
    void shouldFailWhenPaymentDoesNotExist() {
        when(paymentGateway.findByReference("REF-1")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("REF-1"))
                .expectError(PaymentNotFoundException.class)
                .verify();
    }

    @Test
    void shouldRejectBlankReference() {
        assertThatThrownBy(() -> useCase.execute(" "))
                .isInstanceOf(InvalidPaymentException.class)
                .hasMessage("La referencia es obligatoria");
    }

    private Payment payment() {
        return new Payment(
                "pay-1",
                "REF-1",
                "tester@arka.com",
                new BigDecimal("10.00"),
                PaymentStatus.APPROVED,
                "CARD",
                "****visa",
                "SIMULATED_PAYMENT_APPROVED",
                null,
                Instant.parse("2026-04-30T10:00:00Z"),
                null
        );
    }
}
