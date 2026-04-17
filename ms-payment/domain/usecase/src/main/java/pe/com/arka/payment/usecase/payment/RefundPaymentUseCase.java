package pe.com.arka.payment.usecase.payment;

import pe.com.arka.payment.model.payment.Payment;
import pe.com.arka.payment.model.payment.PaymentStatus;
import pe.com.arka.payment.model.payment.RefundPaymentCommand;
import pe.com.arka.payment.model.payment.exceptions.InvalidPaymentException;
import pe.com.arka.payment.model.payment.exceptions.PaymentNotFoundException;
import pe.com.arka.payment.model.payment.gateways.PaymentGateway;
import pe.com.arka.payment.model.payment.gateways.PaymentProcessorGateway;
import reactor.core.publisher.Mono;

public class RefundPaymentUseCase {

    private final PaymentGateway paymentGateway;
    private final PaymentProcessorGateway paymentProcessorGateway;

    public RefundPaymentUseCase(PaymentGateway paymentGateway, PaymentProcessorGateway paymentProcessorGateway) {
        this.paymentGateway = paymentGateway;
        this.paymentProcessorGateway = paymentProcessorGateway;
    }

    public Mono<Payment> execute(RefundPaymentCommand command) {
        validate(command);
        return paymentGateway.findByReference(command.reference())
                .switchIfEmpty(Mono.error(new PaymentNotFoundException(command.reference())))
                .flatMap(payment -> processRefund(payment, command.reason()));
    }

    private Mono<Payment> processRefund(Payment payment, String reason) {
        if (payment.status() == PaymentStatus.REFUNDED) {
            return Mono.just(payment);
        }
        if (payment.status() != PaymentStatus.APPROVED) {
            return Mono.error(new InvalidPaymentException("Solo se puede revertir un pago aprobado"));
        }
        return paymentProcessorGateway.refund(payment, reason)
                .map(result -> new Payment(
                        payment.id(),
                        payment.reference(),
                        payment.customerEmail(),
                        payment.amount(),
                        result.status(),
                        payment.paymentMethod(),
                        payment.paymentTokenMasked(),
                        result.providerResponse(),
                        reason,
                        payment.processedAt(),
                        result.processedAt()
                ))
                .flatMap(paymentGateway::save);
    }

    private void validate(RefundPaymentCommand command) {
        if (command == null || command.reference() == null || command.reference().isBlank()) {
            throw new InvalidPaymentException("La referencia es obligatoria para revertir un pago");
        }
    }
}
