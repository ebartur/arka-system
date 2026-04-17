package pe.com.arka.cart.model.cart;

public record RemoveItemFromCartCommand(
        String customerId,
        String productId
) {
}
