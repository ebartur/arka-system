package pe.com.arka.cart.usecase.cart;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.cart.model.cart.Cart;
import pe.com.arka.cart.model.cart.CartStatus;
import pe.com.arka.cart.model.cart.RemoveItemFromCartCommand;
import pe.com.arka.cart.model.cart.exceptions.InvalidCartException;
import pe.com.arka.cart.model.cart.gateways.CartRepository;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RemoveItemFromCartUseCaseTest {

    @InjectMocks
    private RemoveItemFromCartUseCase useCase;

    @Mock
    private CartRepository cartRepository;

    @Test
    void shouldRemoveItemWhenCommandIsValid() {
        RemoveItemFromCartCommand command = new RemoveItemFromCartCommand("cust-1", "prod-1");
        Cart cart = activeCart();

        when(cartRepository.removeItem(command)).thenReturn(Mono.just(cart));

        StepVerifier.create(useCase.execute(command))
                .expectNext(cart)
                .verifyComplete();

        verify(cartRepository).removeItem(command);
    }

    @Test
    void shouldRejectBlankProductId() {
        assertThatThrownBy(() -> useCase.execute(new RemoveItemFromCartCommand("cust-1", " ")))
                .isInstanceOf(InvalidCartException.class)
                .hasMessage("El productId es obligatorio");
    }

    private Cart activeCart() {
        Instant now = Instant.parse("2026-04-30T10:00:00Z");
        return new Cart(
                "cart-1",
                "cust-1",
                "tester@arka.com",
                CartStatus.ACTIVE,
                List.of(),
                BigDecimal.ZERO,
                now,
                now,
                now.plusSeconds(3600),
                null
        );
    }
}
