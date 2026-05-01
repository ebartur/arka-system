package pe.com.arka.inventory.model.inventory;

import java.math.BigDecimal;
import java.time.Instant;

public record Product(
        String id,
        String sku,
        String name,
        BigDecimal price,
        int stock,
        int minimumThreshold,
        boolean alertSent,
        Instant createdAt,
        Instant updatedAt
) {
}
