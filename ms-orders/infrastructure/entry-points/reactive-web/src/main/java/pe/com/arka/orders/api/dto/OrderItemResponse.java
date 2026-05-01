package pe.com.arka.orders.api.dto;

import pe.com.arka.orders.model.order.OrderItem;

import java.math.BigDecimal;

public record OrderItemResponse(
        String id,
        String productId,
        String sku,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
    public static OrderItemResponse fromDomain(OrderItem item) {
        return new OrderItemResponse(
                item.id(),
                item.productId(),
                item.sku(),
                item.productName(),
                item.quantity(),
                item.unitPrice(),
                item.lineTotal()
        );
    }
}