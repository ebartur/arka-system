package pe.com.arka.cart.model.cart;

import java.math.BigDecimal;

public record AddItemToCartCommand(
        String customerId,
        String customerEmail,
        String productId,
        String sku,
        String productName,
        int quantity,
        BigDecimal unitPrice
) {
}
