package pe.com.arka.cart.api.dto;

import pe.com.arka.cart.model.cart.Cart;
import pe.com.arka.cart.model.cart.CartItem;
import pe.com.arka.cart.model.cart.CartStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CartResponse(
        String cartId,
        String customerId,
        String customerEmail,
        CartStatus status,
        BigDecimal totalAmount,
        int itemCount,
        List<CartItemResponse> items,
        Instant createdAt,
        Instant updatedAt,
        Instant expiresAt,
        Instant abandonedAt
) {

    public static CartResponse fromDomain(Cart cart) {
        List<CartItemResponse> items = cart.items() == null
                ? List.of()
                : cart.items().stream().map(CartItemResponse::fromDomain).toList();

        int itemCount = cart.items() == null
                ? 0
                : cart.items().stream().mapToInt(CartItem::quantity).sum();

        return new CartResponse(
                cart.id(),
                cart.customerId(),
                cart.customerEmail(),
                cart.status(),
                cart.totalAmount(),
                itemCount,
                items,
                cart.createdAt(),
                cart.updatedAt(),
                cart.expiresAt(),
                cart.abandonedAt()
        );
    }
}
