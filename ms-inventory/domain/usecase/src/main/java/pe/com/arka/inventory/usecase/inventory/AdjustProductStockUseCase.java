package pe.com.arka.inventory.usecase.inventory;

import pe.com.arka.inventory.model.inventory.StockAdjustmentCommand;
import pe.com.arka.inventory.model.inventory.StockAdjustmentResult;
import pe.com.arka.inventory.model.inventory.gateways.InventoryGateway;
import pe.com.arka.inventory.model.inventory.exceptions.InvalidStockAdjustmentException;
import reactor.core.publisher.Mono;

public class AdjustProductStockUseCase {

    private final InventoryGateway inventoryGateway;

    public AdjustProductStockUseCase(InventoryGateway inventoryGateway) {
        this.inventoryGateway = inventoryGateway;
    }

    public Mono<StockAdjustmentResult> execute(StockAdjustmentCommand command) {
        validate(command);
        return inventoryGateway.adjustStock(command);
    }

    private void validate(StockAdjustmentCommand command) {
        if (command == null) {
            throw new InvalidStockAdjustmentException("La solicitud de ajuste es obligatoria");
        }
        if (command.productId() == null || command.productId().isBlank()) {
            throw new InvalidStockAdjustmentException("El id del producto es obligatorio");
        }
        if (command.delta() == 0) {
            throw new InvalidStockAdjustmentException("El delta no puede ser cero");
        }
        if (command.reason() == null || command.reason().isBlank()) {
            throw new InvalidStockAdjustmentException("La razón del ajuste es obligatoria");
        }
    }
}
