package pe.com.arka.orders.usecase.order;

import pe.com.arka.orders.model.order.Order;
import pe.com.arka.orders.model.order.exceptions.InvalidOrderException;
import pe.com.arka.orders.model.order.gateways.OrderGateway;
import reactor.core.publisher.Mono;

public class HandleStockReservedUseCase {

    private final OrderGateway orderGateway;

    public HandleStockReservedUseCase(OrderGateway orderGateway) {
        this.orderGateway = orderGateway;
    }

    public Mono<Order> execute(String orderId) {
        validate(orderId);
        return orderGateway.handleStockReserved(orderId);
    }

    private void validate(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidOrderException("El orderId es obligatorio");
        }
    }
}