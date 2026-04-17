package pe.com.arka.orders.api.dto;

import pe.com.arka.orders.model.order.CreateOrderItemCommand;

import java.math.BigDecimal;

public record CreateOrderItemRequest(
        String productId,
        String sku,
        String productName,
        int quantity,
        BigDecimal unitPrice
) {
    public CreateOrderItemCommand toCommand() {
        return new CreateOrderItemCommand(productId, sku, productName, quantity, unitPrice);
    }
}