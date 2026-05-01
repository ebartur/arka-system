package pe.com.arka.cart.model.cart;

import java.math.BigDecimal;

public record CartItem(
        String productId,
        String sku,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
