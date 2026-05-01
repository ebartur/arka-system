package pe.com.arka.cart.usecase.cart;

import pe.com.arka.cart.model.cart.Cart;
import pe.com.arka.cart.model.cart.RemoveItemFromCartCommand;
import pe.com.arka.cart.model.cart.exceptions.InvalidCartException;
import pe.com.arka.cart.model.cart.gateways.CartRepository;
import reactor.core.publisher.Mono;

public class RemoveItemFromCartUseCase {

    private final CartRepository cartRepository;

    public RemoveItemFromCartUseCase(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    public Mono<Cart> execute(RemoveItemFromCartCommand command) {
        validate(command);
        return cartRepository.removeItem(command);
    }

    private void validate(RemoveItemFromCartCommand command) {
        if (command == null) {
            throw new InvalidCartException("La solicitud de eliminacion es obligatoria");
        }
        if (command.customerId() == null || command.customerId().isBlank()) {
            throw new InvalidCartException("El customerId es obligatorio");
        }
        if (command.productId() == null || command.productId().isBlank()) {
            throw new InvalidCartException("El productId es obligatorio");
        }
    }
}
