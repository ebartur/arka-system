package pe.com.arka.cart.usecase.cart;

import pe.com.arka.cart.model.cart.Cart;
import pe.com.arka.cart.model.cart.exceptions.CartNotFoundException;
import pe.com.arka.cart.model.cart.exceptions.InvalidCartException;
import pe.com.arka.cart.model.cart.gateways.CartRepository;
import reactor.core.publisher.Mono;

public class GetCartByCustomerUseCase {

    private final CartRepository cartRepository;

    public GetCartByCustomerUseCase(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    public Mono<Cart> execute(String customerId) {
        validate(customerId);
        return cartRepository.findActiveCartByCustomerId(customerId)
                .switchIfEmpty(Mono.error(new CartNotFoundException(
                        "No se encontro un carrito activo para customerId=" + customerId
                )));
    }

    private void validate(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new InvalidCartException("El customerId es obligatorio");
        }
    }
}
