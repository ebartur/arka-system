package pe.com.arka.cart.usecase.cart;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.cart.model.cart.AddItemToCartCommand;
import pe.com.arka.cart.model.cart.Cart;
import pe.com.arka.cart.model.cart.CartStatus;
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
class AddItemToCartUseCaseTest {

    @InjectMocks
    private AddItemToCartUseCase useCase;

    @Mock
    private CartRepository cartRepository;

    @Test
    void shouldAddItemWhenCommandIsValid() {
        AddItemToCartCommand command = validCommand();
        Cart cart = activeCart();

        when(cartRepository.addItem(command)).thenReturn(Mono.just(cart));

        StepVerifier.create(useCase.execute(command))
                .expectNext(cart)
                .verifyComplete();

        verify(cartRepository).addItem(command);
    }

    @Test
    void shouldRejectInvalidCommand() {
        assertThatThrownBy(() -> useCase.execute(new AddItemToCartCommand(
                "cust-1",
                "tester@arka.com",
                "prod-1",
                "SKU-1",
                "Producto",
                0,
                BigDecimal.TEN
        )))
                .isInstanceOf(InvalidCartException.class)
                .hasMessage("La cantidad debe ser mayor que cero");
    }

    @Test
    void shouldRejectNullCommand() {
        assertThatThrownBy(() -> useCase.execute(null))
                .isInstanceOf(InvalidCartException.class)
                .hasMessage("La solicitud del carrito es obligatoria");
    }

    private AddItemToCartCommand validCommand() {
        return new AddItemToCartCommand(
                "cust-1",
                "tester@arka.com",
                "prod-1",
                "SKU-1",
                "Producto",
                2,
                new BigDecimal("10.00")
        );
    }

    private Cart activeCart() {
        Instant now = Instant.parse("2026-04-30T10:00:00Z");
        return new Cart(
                "cart-1",
                "cust-1",
                "tester@arka.com",
                CartStatus.ACTIVE,
                List.of(),
                new BigDecimal("20.00"),
                now,
                now,
                now.plusSeconds(3600),
                null
        );
    }
}
