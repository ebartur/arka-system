package pe.com.arka.cart.model.cart.gateways;

import pe.com.arka.cart.model.cart.AddItemToCartCommand;
import pe.com.arka.cart.model.cart.Cart;
import pe.com.arka.cart.model.cart.RemoveItemFromCartCommand;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

public interface CartRepository {
    Mono<Cart> addItem(AddItemToCartCommand command);
    Mono<Cart> findActiveCartByCustomerId(String customerId);
    Mono<Cart> removeItem(RemoveItemFromCartCommand command);
    Flux<Cart> findActiveCartsLastUpdatedBefore(Instant threshold);
    Mono<Cart> markCartAsAbandoned(String cartId, Instant abandonedAt);
}
