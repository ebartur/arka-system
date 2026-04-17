package pe.com.arka.inventory.model.inventory;

import java.util.List;

public record OrderStockReservationCommand(
        String orderId,
        String reference,
        List<OrderStockReservationItem> items
) {
}
