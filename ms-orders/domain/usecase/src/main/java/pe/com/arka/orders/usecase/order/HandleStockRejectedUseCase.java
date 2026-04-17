package pe.com.arka.orders.usecase.order;

import pe.com.arka.orders.model.order.Order;
import pe.com.arka.orders.model.order.exceptions.InvalidOrderException;
import pe.com.arka.orders.model.order.gateways.OrderGateway;
import pe.com.arka.orders.model.payment.PaymentRefundCommand;
import pe.com.arka.orders.model.payment.gateways.PaymentGateway;
import reactor.core.publisher.Mono;

public class HandleStockRejectedUseCase {

    private static final String DEFAULT_REASON = "INSUFFICIENT_STOCK";

    private final OrderGateway orderGateway;
    private final PaymentGateway paymentGateway;

    public HandleStockRejectedUseCase(OrderGateway orderGateway, PaymentGateway paymentGateway) {
        this.orderGateway = orderGateway;
        this.paymentGateway = paymentGateway;
    }

    public Mono<Order> execute(String orderId, String reason) {
        validate(orderId);
        String resolvedReason = (reason == null || reason.isBlank()) ? DEFAULT_REASON : reason;
        return orderGateway.findOrderById(orderId)
                .flatMap(order -> paymentGateway.refund(new PaymentRefundCommand(order.reference(), resolvedReason))
                        .then(orderGateway.handleStockRejected(orderId, resolvedReason)));
    }

    private void validate(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidOrderException("El orderId es obligatorio");
        }
    }
}
