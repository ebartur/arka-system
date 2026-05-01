package pe.com.arka.cart.api.dto;

import pe.com.arka.cart.model.cart.Cart;

import java.time.Instant;
import java.util.List;

public record CartAbandonmentCheckResponse(
        int processedCount,
        Instant checkedAt,
        List<CartResponse> carts
) {

    public static CartAbandonmentCheckResponse fromDomain(List<Cart> carts, Instant checkedAt) {
        List<CartResponse> responses = carts.stream()
                .map(CartResponse::fromDomain)
                .toList();
        return new CartAbandonmentCheckResponse(responses.size(), checkedAt, responses);
    }
}
