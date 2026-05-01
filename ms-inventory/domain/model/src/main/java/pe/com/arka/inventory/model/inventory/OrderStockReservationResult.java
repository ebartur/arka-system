package pe.com.arka.inventory.model.inventory;

import java.time.Instant;

public record OrderStockReservationResult(
        String orderId,
        boolean reserved,
        String reason,
        Instant occurredAt
) {
}
