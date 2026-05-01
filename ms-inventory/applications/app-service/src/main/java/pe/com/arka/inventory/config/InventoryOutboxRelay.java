package pe.com.arka.inventory.config;

import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import io.cloudevents.jackson.JsonCloudEventData;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.reactivecommons.api.domain.DomainEventBus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import pe.com.arka.inventory.events.ReactiveEventsGateway;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;

import static reactor.core.publisher.Mono.from;

@Log
@Configuration
@EnableScheduling
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "inventory.outbox.relay", name = "enabled", havingValue = "true", matchIfMissing = true)
public class InventoryOutboxRelay {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_PROCESSING = "PROCESSING";
    private static final String STATUS_SENT = "SENT";
    private static final int MAX_ERROR_LENGTH = 500;

    private final DatabaseClient databaseClient;
    private final DomainEventBus domainEventBus;
    private final ObjectMapper objectMapper;
    private final AtomicBoolean running = new AtomicBoolean(false);

    @Value("${inventory.outbox.relay.batch-size:20}")
    private int batchSize;

    @Value("${inventory.outbox.relay.processing-timeout-ms:30000}")
    private long processingTimeoutMs;

    @Scheduled(
            initialDelayString = "${inventory.outbox.relay.initial-delay:2000}",
            fixedDelayString = "${inventory.outbox.relay.fixed-delay:1000}"
    )
    public void publishPendingEvents() {
        if (!running.compareAndSet(false, true)) {
            return;
        }

        relayPendingEvents()
                .doFinally(signalType -> running.set(false))
                .subscribe(
                        ignored -> { },
                        error -> log.log(Level.WARNING, "Inventory outbox relay failed: {0}", error.getMessage())
                );
    }

    private Mono<Void> relayPendingEvents() {
        return claimPendingEvents(Math.max(batchSize, 1))
                .concatMap(this::publishAndMarkSent)
                .then();
    }

    private Flux<OutboxRecord> claimPendingEvents(int requestedBatchSize) {
        OffsetDateTime claimedAt = OffsetDateTime.now();
        OffsetDateTime reclaimBefore = claimedAt.minus(Duration.ofMillis(Math.max(processingTimeoutMs, 1000L)));
        return databaseClient.sql("""
                        WITH claimed AS (
                            SELECT id
                            FROM outbox_events
                            WHERE status = :pending
                               OR (
                                    status = :processing
                                AND status_updated_at < :reclaimBefore
                               )
                            ORDER BY occurred_at ASC
                            LIMIT :limit
                            FOR UPDATE SKIP LOCKED
                        )
                        UPDATE outbox_events o
                        SET status = :processing,
                            status_updated_at = :claimedAt,
                            attempt_count = COALESCE(o.attempt_count, 0) + 1,
                            last_error = NULL
                        FROM claimed
                        WHERE o.id = claimed.id
                        RETURNING o.id,
                                  o.event_type,
                                  o.payload::text AS payload_text,
                                  o.attempt_count
                        """)
                .bind("pending", STATUS_PENDING)
                .bind("processing", STATUS_PROCESSING)
                .bind("reclaimBefore", reclaimBefore)
                .bind("claimedAt", claimedAt)
                .bind("limit", requestedBatchSize)
                .map((row, metadata) -> new OutboxRecord(
                        row.get("id", String.class),
                        row.get("event_type", String.class),
                        row.get("payload_text", String.class),
                        row.get("attempt_count", Integer.class)
                ))
                .all();
    }

    private Mono<Void> publishAndMarkSent(OutboxRecord record) {
        return emit(record)
                .then(markSent(record.id()))
                .onErrorResume(error -> markPending(record.id(), error)
                        .onErrorResume(resetError -> Mono.empty())
                        .then(Mono.fromRunnable(() -> log.log(
                                Level.WARNING,
                                "No se pudo publicar el evento de outbox {0} ({1}) en intento {2}: {3}",
                                new Object[]{
                                        record.id(),
                                        record.eventType(),
                                        record.attemptCount(),
                                        error.getMessage()
                                }
                        ))));
    }

    private Mono<Void> emit(OutboxRecord record) {
        return Mono.fromCallable(() -> buildCloudEvent(record))
                .flatMap(cloudEvent -> from(domainEventBus.emit(cloudEvent)));
    }

    private Mono<Void> markSent(String outboxId) {
        return databaseClient.sql("""
                        UPDATE outbox_events
                        SET status = :status,
                            status_updated_at = :statusUpdatedAt,
                            last_error = NULL
                        WHERE id = :id
                        """)
                .bind("status", STATUS_SENT)
                .bind("statusUpdatedAt", OffsetDateTime.now())
                .bind("id", outboxId)
                .fetch()
                .rowsUpdated()
                .then();
    }

    private Mono<Void> markPending(String outboxId, Throwable error) {
        return databaseClient.sql("""
                        UPDATE outbox_events
                        SET status = :status,
                            status_updated_at = :statusUpdatedAt,
                            last_error = :lastError
                        WHERE id = :id
                        """)
                .bind("status", STATUS_PENDING)
                .bind("statusUpdatedAt", OffsetDateTime.now())
                .bind("lastError", truncateError(error))
                .bind("id", outboxId)
                .fetch()
                .rowsUpdated()
                .then();
    }

    private String truncateError(Throwable error) {
        String message = error == null ? "Unknown relay error" : error.getMessage();
        if (message == null || message.isBlank()) {
            message = error == null ? "Unknown relay error" : error.getClass().getSimpleName();
        }
        return message.length() <= MAX_ERROR_LENGTH ? message : message.substring(0, MAX_ERROR_LENGTH);
    }

    private CloudEvent buildCloudEvent(OutboxRecord record) throws Exception {
        JsonNode payload = objectMapper.readTree(record.payload());
        return CloudEventBuilder.v1()
                .withId(record.id())
                .withSource(URI.create(ReactiveEventsGateway.EVENT_SOURCE))
                .withType(record.eventType())
                .withTime(OffsetDateTime.now())
                .withData("application/json", JsonCloudEventData.wrap(payload))
                .build();
    }

    private record OutboxRecord(String id, String eventType, String payload, Integer attemptCount) {
    }
}
