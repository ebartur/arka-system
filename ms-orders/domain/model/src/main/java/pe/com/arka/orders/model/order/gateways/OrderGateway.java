package pe.com.arka.orders.model.order.gateways;

import pe.com.arka.orders.model.order.CreateOrderCommand;
import pe.com.arka.orders.model.order.Order;
import pe.com.arka.orders.model.order.OrderHistoryPage;
import reactor.core.publisher.Mono;

public interface OrderGateway {
    Mono<Order> createOrder(CreateOrderCommand command);
    Mono<Order> handleStockReserved(String orderId);
    Mono<Order> handleStockRejected(String orderId, String reason);
    Mono<Order> findOrderById(String orderId);
    Mono<OrderHistoryPage> findOrdersByCustomerEmail(String customerEmail, int page, int size);
    Mono<Order> findOrderByIdAndCustomerEmail(String orderId, String customerEmail);
}
