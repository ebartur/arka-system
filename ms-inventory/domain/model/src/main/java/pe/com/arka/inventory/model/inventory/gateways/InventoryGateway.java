package pe.com.arka.inventory.model.inventory.gateways;

import pe.com.arka.inventory.model.inventory.StockAdjustmentCommand;
import pe.com.arka.inventory.model.inventory.StockAdjustmentResult;
import pe.com.arka.inventory.model.inventory.CatalogProductRegistrationCommand;
import pe.com.arka.inventory.model.inventory.OrderStockReservationCommand;
import pe.com.arka.inventory.model.inventory.OrderStockReservationResult;
import pe.com.arka.inventory.model.inventory.Product;
import reactor.core.publisher.Mono;

public interface InventoryGateway {
    Mono<Void> registerCatalogProduct(CatalogProductRegistrationCommand command);
    Mono<Product> getProductById(String productId);
    Mono<StockAdjustmentResult> adjustStock(StockAdjustmentCommand command);
    Mono<OrderStockReservationResult> reserveStockForOrder(OrderStockReservationCommand command);
}
