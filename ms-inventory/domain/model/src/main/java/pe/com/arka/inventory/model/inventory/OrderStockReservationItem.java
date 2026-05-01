package pe.com.arka.inventory.model.inventory;

public record OrderStockReservationItem(
        String productId,
        String sku,
        String productName,
        int quantity
) {
}
