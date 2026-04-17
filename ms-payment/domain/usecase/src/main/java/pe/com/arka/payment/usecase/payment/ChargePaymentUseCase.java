package pe.com.arka.payment.usecase.payment;

import pe.com.arka.payment.model.payment.ChargePaymentCommand;
import pe.com.arka.payment.model.payment.Payment;
import pe.com.arka.payment.model.payment.PaymentProcessorResult;
import pe.com.arka.payment.model.payment.exceptions.InvalidPaymentException;
import pe.com.arka.payment.model.payment.gateways.PaymentGateway;
import pe.com.arka.payment.model.payment.gateways.PaymentProcessorGateway;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

public class ChargePaymentUseCase {

    private final PaymentGateway paymentGateway;
    private final PaymentProcessorGateway paymentProcessorGateway;

    public ChargePaymentUseCase(PaymentGateway paymentGateway, PaymentProcessorGateway paymentProcessorGateway) {
        this.paymentGateway = paymentGateway;
        this.paymentProcessorGateway = paymentProcessorGateway;
    }

    public Mono<Payment> execute(ChargePaymentCommand command) {
        validate(command);
        return paymentGateway.findByReference(command.reference())
                .switchIfEmpty(Mono.defer(() -> processNewCharge(command)));
    }

    private Mono<Payment> processNewCharge(ChargePaymentCommand command) {
        return paymentProcessorGateway.charge(command)
                .map(result -> buildPayment(command, result))
                .flatMap(paymentGateway::save);
    }

    private Payment buildPayment(ChargePaymentCommand command, PaymentProcessorResult result) {
        return new Payment(
                UUID.randomUUID().toString(),
                command.reference(),
                command.customerEmail(),
                normalize(command.amount()),
                result.status(),
                command.paymentMethod(),
                result.maskedToken(),
                result.providerResponse(),
                null,
                result.processedAt(),
                null
        );
    }

    private void validate(ChargePaymentCommand command) {
        if (command == null) {
            throw new InvalidPaymentException("La solicitud de pago es obligatoria");
        }
        if (isBlank(command.reference())) {
            throw new InvalidPaymentException("La referencia es obligatoria");
        }
        if (isBlank(command.customerEmail())) {
            throw new InvalidPaymentException("El customerEmail es obligatorio");
        }
        if (command.amount() == null || command.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPaymentException("El amount debe ser mayor que cero");
        }
        if (isBlank(command.paymentMethod())) {
            throw new InvalidPaymentException("El paymentMethod es obligatorio");
        }
        if (isBlank(command.paymentToken())) {
            throw new InvalidPaymentException("El paymentToken es obligatorio");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private BigDecimal normalize(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
