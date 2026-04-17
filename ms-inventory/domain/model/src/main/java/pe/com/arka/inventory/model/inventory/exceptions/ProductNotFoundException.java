package pe.com.arka.inventory.model.inventory.exceptions;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String productId) {
        super("No existe el producto %s".formatted(productId));
    }
}
