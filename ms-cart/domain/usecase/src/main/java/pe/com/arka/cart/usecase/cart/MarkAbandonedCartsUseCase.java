package pe.com.arka.cart.usecase.cart;

import pe.com.arka.cart.model.cart.Cart;
import pe.com.arka.cart.model.cart.CartAbandonedEvent;
import pe.com.arka.cart.model.cart.gateways.CartRepository;
import pe.com.arka.cart.model.events.gateways.EventsGateway;
import reactor.core.publisher.Flux;

import java.time.Instant;
import java.util.Objects;

public class MarkAbandonedCartsUseCase {

    private final CartRepository cartRepository;
    private final EventsGateway eventsGateway;

    public MarkAbandonedCartsUseCase(CartRepository cartRepository, EventsGateway eventsGateway) {
        this.cartRepository = cartRepository;
        this.eventsGateway = eventsGateway;
    }

    public Flux<Cart> execute(Instant threshold, Instant abandonedAt) {
        Instant effectiveThreshold = Objects.requireNonNullElseGet(threshold, Instant::now);
        Instant effectiveAbandonedAt = Objects.requireNonNullElse(abandonedAt, effectiveThreshold);

        return cartRepository.findActiveCartsLastUpdatedBefore(effectiveThreshold)
                .flatMap(cart -> cartRepository.markCartAsAbandoned(cart.id(), effectiveAbandonedAt)
                        .flatMap(updatedCart -> eventsGateway.emit(toEvent(updatedCart, effectiveAbandonedAt))
                                .thenReturn(updatedCart)));
    }

    private CartAbandonedEvent toEvent(Cart cart, Instant occurredAt) {
        int itemCount = cart.items() == null
                ? 0
                : cart.items().stream().mapToInt(item -> item.quantity()).sum();

        return new CartAbandonedEvent(
                cart.id(),
                cart.customerId(),
                cart.customerEmail(),
                itemCount,
                cart.totalAmount(),
                occurredAt
        );
    }
}
