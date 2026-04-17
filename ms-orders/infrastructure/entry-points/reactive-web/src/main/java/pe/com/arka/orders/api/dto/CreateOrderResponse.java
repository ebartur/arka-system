package pe.com.arka.orders.api.dto;

import pe.com.arka.orders.model.order.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CreateOrderResponse(
        String orderId,
        String customerId,
        String customerEmail,
        String reference,
        String status,
        BigDecimal totalAmount,
        List<OrderItemResponse> items,
        Instant createdAt
) {
    public static CreateOrderResponse fromDomain(Order order) {
        return new CreateOrderResponse(
                order.id(),
                order.customerId(),
                order.customerEmail(),
                order.reference(),
                order.status().name(),
                order.totalAmount(),
                order.items().stream().map(OrderItemResponse::fromDomain).toList(),
                order.createdAt()
        );
    }
}