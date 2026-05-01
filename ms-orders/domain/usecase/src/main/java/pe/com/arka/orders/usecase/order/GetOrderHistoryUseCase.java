package pe.com.arka.orders.usecase.order;

import pe.com.arka.orders.model.order.OrderHistoryPage;
import pe.com.arka.orders.model.order.exceptions.InvalidOrderException;
import pe.com.arka.orders.model.order.gateways.OrderGateway;
import reactor.core.publisher.Mono;

public class GetOrderHistoryUseCase {

    private final OrderGateway orderGateway;

    public GetOrderHistoryUseCase(OrderGateway orderGateway) {
        this.orderGateway = orderGateway;
    }

    public Mono<OrderHistoryPage> execute(String customerEmail, int page, int size) {
        validate(customerEmail, page, size);
        return orderGateway.findOrdersByCustomerEmail(customerEmail, page, size);
    }

    private void validate(String customerEmail, int page, int size) {
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new InvalidOrderException("El encabezado X-User-Email es obligatorio para consultar /me");
        }
        if (page < 0) {
            throw new InvalidOrderException("La pagina debe ser mayor o igual que cero");
        }
        if (size <= 0 || size > 100) {
            throw new InvalidOrderException("El size debe estar entre 1 y 100");
        }
    }
}
