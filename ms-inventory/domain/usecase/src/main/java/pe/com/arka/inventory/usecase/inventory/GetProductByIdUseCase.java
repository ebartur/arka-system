package pe.com.arka.inventory.usecase.inventory;

import pe.com.arka.inventory.model.inventory.Product;
import pe.com.arka.inventory.model.inventory.gateways.InventoryGateway;
import reactor.core.publisher.Mono;

public class GetProductByIdUseCase {

    private final InventoryGateway inventoryGateway;

    public GetProductByIdUseCase(InventoryGateway inventoryGateway) {
        this.inventoryGateway = inventoryGateway;
    }

    public Mono<Product> execute(String productId) {
        return inventoryGateway.getProductById(productId);
    }
}
