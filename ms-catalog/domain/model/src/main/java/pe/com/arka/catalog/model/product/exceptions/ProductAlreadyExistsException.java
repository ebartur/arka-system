package pe.com.arka.catalog.model.product.exceptions;

public class ProductAlreadyExistsException extends DomainException {

    public ProductAlreadyExistsException(String sku) {
        super("PRODUCT_ALREADY_EXISTS", ErrorCategory.CONFLICT, "Producto ya existe con sku=" + sku);
    }
}
