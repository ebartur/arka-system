package pe.com.arka.catalog.mongo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "outbox_events")
public class CatalogOutboxEventDocument {
    @Id
    private String id;
    private String aggregateType;
    private String aggregateId;
    private String eventType;
    private String payload;
    @Indexed
    private String status;
    private Instant occurredAt;
    @Indexed
    private Instant statusUpdatedAt;
    private Integer attemptCount;
    private String lastError;

    public static CatalogOutboxEventDocument pending(
            String id,
            String aggregateType,
            String aggregateId,
            String eventType,
            String payload,
            Instant occurredAt
    ) {
        return CatalogOutboxEventDocument.builder()
                .id(id)
                .aggregateType(aggregateType)
                .aggregateId(aggregateId)
                .eventType(eventType)
                .payload(payload)
                .status("PENDING")
                .occurredAt(occurredAt)
                .statusUpdatedAt(occurredAt)
                .attemptCount(0)
                .lastError(null)
                .build();
    }
}
