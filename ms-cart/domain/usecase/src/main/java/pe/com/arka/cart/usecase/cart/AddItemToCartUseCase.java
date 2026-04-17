package pe.com.arka.cart.usecase.cart;

import pe.com.arka.cart.model.cart.AddItemToCartCommand;
import pe.com.arka.cart.model.cart.Cart;
import pe.com.arka.cart.model.cart.exceptions.InvalidCartException;
import pe.com.arka.cart.model.cart.gateways.CartRepository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public class AddItemToCartUseCase {

    private final CartRepository cartRepository;

    public AddItemToCartUseCase(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    public Mono<Cart> execute(AddItemToCartCommand command) {
        validate(command);
        return cartRepository.addItem(command);
    }

    private void validate(AddItemToCartCommand command) {
        if (command == null) {
            throw new InvalidCartException("La solicitud del carrito es obligatoria");
        }
        if (command.customerId() == null || command.customerId().isBlank()) {
            throw new InvalidCartException("El customerId es obligatorio");
        }
        if (command.customerEmail() == null || command.customerEmail().isBlank()) {
            throw new InvalidCartException("El customerEmail es obligatorio");
        }
        if (command.productId() == null || command.productId().isBlank()) {
            throw new InvalidCartException("El productId es obligatorio");
        }
        if (command.sku() == null || command.sku().isBlank()) {
            throw new InvalidCartException("El sku es obligatorio");
        }
        if (command.productName() == null || command.productName().isBlank()) {
            throw new InvalidCartException("El productName es obligatorio");
        }
        if (command.quantity() <= 0) {
            throw new InvalidCartException("La cantidad debe ser mayor que cero");
        }
        if (command.unitPrice() == null || command.unitPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidCartException("El unitPrice debe ser mayor o igual que cero");
        }
    }
}
