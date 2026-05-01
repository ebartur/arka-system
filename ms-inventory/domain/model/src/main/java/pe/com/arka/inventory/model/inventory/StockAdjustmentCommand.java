package pe.com.arka.inventory.model.inventory;

public record StockAdjustmentCommand(
        String productId,
        int delta,
        String reason,
        String reference
) {
}
