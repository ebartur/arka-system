package pe.com.arka.orders.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.arka.orders.model.order.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Schema(description = "Respuesta con el estado actual de una orden")
public record CreateOrderResponse(
        @Schema(example = "42e8e88d-0fee-4a2b-85ac-65ff7b009dbb")
        String orderId,
        @Schema(example = "cust-int-2")
        String customerId,
        @Schema(example = "tester@arka.com")
        String customerEmail,
        @Schema(example = "INTEGRAL-OK-1776980408")
        String reference,
        @Schema(example = "CONFIRMED")
        String status,
        @Schema(example = "950.00")
        BigDecimal totalAmount,
        List<OrderItemResponse> items,
        @Schema(example = "2026-04-23T16:40:08.672389Z")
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
