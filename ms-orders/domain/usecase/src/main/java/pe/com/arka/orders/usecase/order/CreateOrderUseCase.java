package pe.com.arka.orders.usecase.order;

import pe.com.arka.orders.model.order.CreateOrderCommand;
import pe.com.arka.orders.model.order.CreateOrderItemCommand;
import pe.com.arka.orders.model.order.Order;
import pe.com.arka.orders.model.order.exceptions.InvalidOrderException;
import pe.com.arka.orders.model.order.gateways.OrderGateway;
import pe.com.arka.orders.model.payment.PaymentChargeCommand;
import pe.com.arka.orders.model.payment.PaymentStatus;
import pe.com.arka.orders.model.payment.gateways.PaymentGateway;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CreateOrderUseCase {

    private final OrderGateway orderGateway;
    private final PaymentGateway paymentGateway;

    public CreateOrderUseCase(OrderGateway orderGateway, PaymentGateway paymentGateway) {
        this.orderGateway = orderGateway;
        this.paymentGateway = paymentGateway;
    }

    public Mono<Order> execute(CreateOrderCommand command) {
        validate(command);
        BigDecimal totalAmount = calculateTotal(command);
        return paymentGateway.charge(new PaymentChargeCommand(
                        command.reference(),
                        command.customerEmail(),
                        totalAmount,
                        command.paymentMethod(),
                        command.paymentToken()
                ))
                .flatMap(result -> {
                    if (result.status() != PaymentStatus.APPROVED) {
                        return Mono.error(new InvalidOrderException("El pago fue rechazado para la referencia " + command.reference()));
                    }
                    return orderGateway.createOrder(command);
                });
    }

    private void validate(CreateOrderCommand command) {
        if (command == null) {
            throw new InvalidOrderException("La solicitud de orden es obligatoria");
        }
        if (command.customerId() == null || command.customerId().isBlank()) {
            throw new InvalidOrderException("El customerId es obligatorio");
        }
        if (command.customerEmail() == null || command.customerEmail().isBlank()) {
            throw new InvalidOrderException("El customerEmail es obligatorio");
        }
        if (command.reference() == null || command.reference().isBlank()) {
            throw new InvalidOrderException("La referencia de la orden es obligatoria");
        }
        if (command.paymentMethod() == null || command.paymentMethod().isBlank()) {
            throw new InvalidOrderException("El paymentMethod es obligatorio");
        }
        if (command.paymentToken() == null || command.paymentToken().isBlank()) {
            throw new InvalidOrderException("El paymentToken es obligatorio");
        }
        if (command.items() == null || command.items().isEmpty()) {
            throw new InvalidOrderException("La orden debe incluir al menos un item");
        }

        for (int index = 0; index < command.items().size(); index++) {
            validateItem(command.items().get(index), index + 1);
        }
    }

    private void validateItem(CreateOrderItemCommand item, int index) {
        if (item == null) {
            throw new InvalidOrderException("El item " + index + " es obligatorio");
        }
        if (item.productId() == null || item.productId().isBlank()) {
            throw new InvalidOrderException("El productId del item " + index + " es obligatorio");
        }
        if (item.sku() == null || item.sku().isBlank()) {
            throw new InvalidOrderException("El sku del item " + index + " es obligatorio");
        }
        if (item.quantity() <= 0) {
            throw new InvalidOrderException("La cantidad del item " + index + " debe ser mayor que cero");
        }
        if (item.unitPrice() == null || item.unitPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidOrderException("El unitPrice del item " + index + " debe ser mayor o igual que cero");
        }
    }

    private BigDecimal calculateTotal(CreateOrderCommand command) {
        return command.items().stream()
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .map(amount -> amount.setScale(2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), BigDecimal::add);
    }
}
