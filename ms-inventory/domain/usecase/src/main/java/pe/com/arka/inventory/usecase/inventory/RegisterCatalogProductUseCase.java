package pe.com.arka.inventory.usecase.inventory;

import pe.com.arka.inventory.model.inventory.CatalogProductRegistrationCommand;
import pe.com.arka.inventory.model.inventory.exceptions.InvalidStockAdjustmentException;
import pe.com.arka.inventory.model.inventory.gateways.InventoryGateway;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public class RegisterCatalogProductUseCase {

    private final InventoryGateway inventoryGateway;

    public RegisterCatalogProductUseCase(InventoryGateway inventoryGateway) {
        this.inventoryGateway = inventoryGateway;
    }

    public Mono<Void> execute(CatalogProductRegistrationCommand command) {
        validate(command);
        return inventoryGateway.registerCatalogProduct(command);
    }

    private void validate(CatalogProductRegistrationCommand command) {
        if (command == null) {
            throw new InvalidStockAdjustmentException("La solicitud de catalog product es obligatoria");
        }
        if (isBlank(command.productId())) {
            throw new InvalidStockAdjustmentException("El productId es obligatorio");
        }
        if (isBlank(command.sku())) {
            throw new InvalidStockAdjustmentException("El sku es obligatorio");
        }
        if (isBlank(command.name())) {
            throw new InvalidStockAdjustmentException("El name es obligatorio");
        }
        if (command.price() == null || command.price().compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidStockAdjustmentException("El price debe ser mayor o igual a cero");
        }
        if (command.initialStock() == null || command.initialStock() < 0) {
            throw new InvalidStockAdjustmentException("El stock inicial debe ser mayor o igual a cero");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
