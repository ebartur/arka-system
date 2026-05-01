package pe.com.arka.orders.usecase.order;

import pe.com.arka.orders.model.order.Order;
import pe.com.arka.orders.model.order.exceptions.InvalidOrderException;
import pe.com.arka.orders.model.order.exceptions.OrderNotFoundException;
import pe.com.arka.orders.model.order.gateways.OrderGateway;
import reactor.core.publisher.Mono;

public class GetOrderDetailUseCase {

    private final OrderGateway orderGateway;

    public GetOrderDetailUseCase(OrderGateway orderGateway) {
        this.orderGateway = orderGateway;
    }

    public Mono<Order> execute(String orderId, String customerEmail) {
        validate(orderId, customerEmail);
        return orderGateway.findOrderByIdAndCustomerEmail(orderId, customerEmail)
                .switchIfEmpty(Mono.error(new OrderNotFoundException(orderId)));
    }

    private void validate(String orderId, String customerEmail) {
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidOrderException("El orderId es obligatorio");
        }
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new InvalidOrderException("El encabezado X-User-Email es obligatorio para consultar /me");
        }
    }
}
