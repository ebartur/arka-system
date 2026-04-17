package pe.com.arka.cart.api.dto;

import pe.com.arka.cart.model.cart.CartItem;

import java.math.BigDecimal;

public record CartItemResponse(
        String productId,
        String sku,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {

    public static CartItemResponse fromDomain(CartItem item) {
        return new CartItemResponse(
                item.productId(),
                item.sku(),
                item.productName(),
                item.quantity(),
                item.unitPrice(),
                item.lineTotal()
        );
    }
}
