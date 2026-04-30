package pe.com.arka.inventory.model.inventory.exceptions;

public class ProductNotFoundException extends DomainException {
    public ProductNotFoundException(String productId) {
        super("PRODUCT_NOT_FOUND", ErrorCategory.NOT_FOUND, "No existe el producto %s".formatted(productId));
    }
}
