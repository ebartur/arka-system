package pe.com.arka.inventory.usecase.inventory;

import pe.com.arka.inventory.model.inventory.OrderStockReservationCommand;
import pe.com.arka.inventory.model.inventory.OrderStockReservationItem;
import pe.com.arka.inventory.model.inventory.OrderStockReservationResult;
import pe.com.arka.inventory.model.inventory.exceptions.InvalidStockAdjustmentException;
import pe.com.arka.inventory.model.inventory.gateways.InventoryGateway;
import reactor.core.publisher.Mono;

public class ReserveStockForOrderUseCase {

    private final InventoryGateway inventoryGateway;

    public ReserveStockForOrderUseCase(InventoryGateway inventoryGateway) {
        this.inventoryGateway = inventoryGateway;
    }

    public Mono<OrderStockReservationResult> execute(OrderStockReservationCommand command) {
        validate(command);
        return inventoryGateway.reserveStockForOrder(command);
    }

    private void validate(OrderStockReservationCommand command) {
        if (command == null) {
            throw new InvalidStockAdjustmentException("La solicitud de reserva de stock es obligatoria");
        }
        if (command.orderId() == null || command.orderId().isBlank()) {
            throw new InvalidStockAdjustmentException("El orderId es obligatorio");
        }
        if (command.items() == null || command.items().isEmpty()) {
            throw new InvalidStockAdjustmentException("La orden debe incluir al menos un item");
        }
        for (int index = 0; index < command.items().size(); index++) {
            validateItem(command.items().get(index), index + 1);
        }
    }

    private void validateItem(OrderStockReservationItem item, int index) {
        if (item == null) {
            throw new InvalidStockAdjustmentException("El item " + index + " es obligatorio");
        }
        if (item.productId() == null || item.productId().isBlank()) {
            throw new InvalidStockAdjustmentException("El productId del item " + index + " es obligatorio");
        }
        if (item.quantity() <= 0) {
            throw new InvalidStockAdjustmentException("La cantidad del item " + index + " debe ser mayor que cero");
        }
    }
}
