package pe.com.arka.cart.api.dto;

import pe.com.arka.cart.model.cart.AddItemToCartCommand;

import java.math.BigDecimal;

public record AddCartItemRequest(
        String customerId,
        String customerEmail,
        String productId,
        String sku,
        String productName,
        int quantity,
        BigDecimal unitPrice
) {

    public AddItemToCartCommand toCommand() {
        return new AddItemToCartCommand(
                customerId,
                customerEmail,
                productId,
                sku,
                productName,
                quantity,
                unitPrice
        );
    }
}
