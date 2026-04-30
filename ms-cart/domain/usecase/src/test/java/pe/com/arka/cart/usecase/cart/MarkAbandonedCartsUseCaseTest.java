package pe.com.arka.cart.usecase.cart;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.cart.model.cart.Cart;
import pe.com.arka.cart.model.cart.CartAbandonedEvent;
import pe.com.arka.cart.model.cart.CartItem;
import pe.com.arka.cart.model.cart.CartStatus;
import pe.com.arka.cart.model.cart.gateways.CartRepository;
import pe.com.arka.cart.model.events.gateways.EventsGateway;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarkAbandonedCartsUseCaseTest {

    @InjectMocks
    private MarkAbandonedCartsUseCase useCase;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private EventsGateway eventsGateway;

    @Test
    void shouldMarkCartAsAbandonedAndEmitEvent() {
        Instant threshold = Instant.parse("2026-04-30T09:00:00Z");
        Instant abandonedAt = Instant.parse("2026-04-30T10:00:00Z");
        Cart active = cart(CartStatus.ACTIVE, null);
        Cart abandoned = cart(CartStatus.ABANDONED, abandonedAt);

        when(cartRepository.findActiveCartsLastUpdatedBefore(threshold)).thenReturn(Flux.just(active));
        when(cartRepository.markCartAsAbandoned("cart-1", abandonedAt)).thenReturn(Mono.just(abandoned));
        when(eventsGateway.emit(org.mockito.ArgumentMatchers.any())).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute(threshold, abandonedAt))
                .expectNext(abandoned)
                .verifyComplete();

        ArgumentCaptor<Object> eventCaptor = ArgumentCaptor.forClass(Object.class);
        verify(eventsGateway).emit(eventCaptor.capture());

        CartAbandonedEvent event = (CartAbandonedEvent) eventCaptor.getValue();
        assertThat(event.cartId()).isEqualTo("cart-1");
        assertThat(event.itemCount()).isEqualTo(3);
        assertThat(event.occurredAt()).isEqualTo(abandonedAt);
    }

    private Cart cart(CartStatus status, Instant abandonedAt) {
        Instant now = Instant.parse("2026-04-30T08:00:00Z");
        return new Cart(
                "cart-1",
                "cust-1",
                "tester@arka.com",
                status,
                List.of(
                        new CartItem("prod-1", "SKU-1", "Producto 1", 1, new BigDecimal("10.00"), new BigDecimal("10.00")),
                        new CartItem("prod-2", "SKU-2", "Producto 2", 2, new BigDecimal("15.00"), new BigDecimal("30.00"))
                ),
                new BigDecimal("40.00"),
                now,
                now,
                now.plusSeconds(3600),
                abandonedAt
        );
    }
}
