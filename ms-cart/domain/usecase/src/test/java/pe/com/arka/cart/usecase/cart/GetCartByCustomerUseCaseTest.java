package pe.com.arka.cart.usecase.cart;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.cart.model.cart.Cart;
import pe.com.arka.cart.model.cart.CartStatus;
import pe.com.arka.cart.model.cart.exceptions.CartNotFoundException;
import pe.com.arka.cart.model.cart.exceptions.InvalidCartException;
import pe.com.arka.cart.model.cart.gateways.CartRepository;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetCartByCustomerUseCaseTest {

    @InjectMocks
    private GetCartByCustomerUseCase useCase;

    @Mock
    private CartRepository cartRepository;

    @Test
    void shouldReturnActiveCart() {
        Cart cart = activeCart();
        when(cartRepository.findActiveCartByCustomerId("cust-1")).thenReturn(Mono.just(cart));

        StepVerifier.create(useCase.execute("cust-1"))
                .expectNext(cart)
                .verifyComplete();
    }

    @Test
    void shouldFailWhenCartDoesNotExist() {
        when(cartRepository.findActiveCartByCustomerId("cust-1")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("cust-1"))
                .expectError(CartNotFoundException.class)
                .verify();
    }

    @Test
    void shouldRejectBlankCustomerId() {
        assertThatThrownBy(() -> useCase.execute(" "))
                .isInstanceOf(InvalidCartException.class)
                .hasMessage("El customerId es obligatorio");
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
