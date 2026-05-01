package pe.com.arka.inventory.model.inventory;

import java.time.Instant;

public record OutboxEvent(
        String id,
        String aggregateType,
        String aggregateId,
        String eventType,
        String payload,
        String status,
        Instant occurredAt
) {
}
