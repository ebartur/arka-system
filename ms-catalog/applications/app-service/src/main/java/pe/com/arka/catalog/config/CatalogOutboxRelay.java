package pe.com.arka.catalog.config;

import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import io.cloudevents.jackson.JsonCloudEventData;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.reactivecommons.api.domain.DomainEventBus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import pe.com.arka.catalog.mongo.CatalogOutboxEventDocument;
import pe.com.arka.catalog.mongo.CatalogOutboxMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;

import static reactor.core.publisher.Mono.from;

@Log
@Configuration
@EnableScheduling
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "catalog.outbox.relay", name = "enabled", havingValue = "true", matchIfMissing = true)
public class CatalogOutboxRelay {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_PROCESSING = "PROCESSING";
    private static final String STATUS_SENT = "SENT";
    private static final int MAX_ERROR_LENGTH = 500;
    private static final String EVENT_SOURCE = "https://arka.com/catalog";

    private final CatalogOutboxMongoRepository outboxRepository;
    private final ReactiveMongoTemplate mongoTemplate;
    private final DomainEventBus domainEventBus;
    private final ObjectMapper objectMapper;
    private final AtomicBoolean running = new AtomicBoolean(false);

    @Value("${catalog.outbox.relay.batch-size:20}")
    private int batchSize;

    @Value("${catalog.outbox.relay.processing-timeout-ms:30000}")
    private long processingTimeoutMs;

    @Scheduled(
            initialDelayString = "${catalog.outbox.relay.initial-delay:2000}",
            fixedDelayString = "${catalog.outbox.relay.fixed-delay:1000}"
    )
    public void publishPendingEvents() {
        if (!running.compareAndSet(false, true)) {
            return;
        }

        relayPendingEvents()
                .doFinally(signalType -> running.set(false))
                .subscribe(
                        ignored -> { },
                        error -> log.log(Level.WARNING, "Catalog outbox relay failed: {0}", error.getMessage())
                );
    }

    private Mono<Void> relayPendingEvents() {
        return claimPendingEvents(Math.max(batchSize, 1))
                .concatMap(this::publishAndMarkSent)
                .then();
    }

    private Flux<CatalogOutboxEventDocument> claimPendingEvents(int requestedBatchSize) {
        return Flux.range(0, requestedBatchSize)
                .concatMap(ignored -> claimNextPendingEvent())
                .take(requestedBatchSize);
    }

    private Mono<CatalogOutboxEventDocument> claimNextPendingEvent() {
        Instant claimedAt = Instant.now();
        Instant reclaimBefore = claimedAt.minusMillis(Math.max(processingTimeoutMs, 1000L));

        Query query = new Query(new Criteria().orOperator(
                Criteria.where("status").is(STATUS_PENDING),
                new Criteria().andOperator(
                        Criteria.where("status").is(STATUS_PROCESSING),
                        Criteria.where("statusUpdatedAt").lt(reclaimBefore)
                )
        )).with(Sort.by(Sort.Direction.ASC, "occurredAt"));

        Update update = new Update()
                .set("status", STATUS_PROCESSING)
                .set("statusUpdatedAt", claimedAt)
                .inc("attemptCount", 1)
                .unset("lastError");

        return mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                CatalogOutboxEventDocument.class
        );
    }

    private Mono<Void> publishAndMarkSent(CatalogOutboxEventDocument record) {
        return emit(record)
                .then(markSent(record.getId()))
                .onErrorResume(error -> markPending(record.getId(), error)
                        .onErrorResume(resetError -> Mono.empty())
                        .then(Mono.fromRunnable(() -> log.log(
                                Level.WARNING,
                                "No se pudo publicar el evento de outbox {0} ({1}) en intento {2}: {3}",
                                new Object[]{
                                        record.getId(),
                                        record.getEventType(),
                                        record.getAttemptCount(),
                                        error.getMessage()
                                }
                        ))));
    }

    private Mono<Void> emit(CatalogOutboxEventDocument record) {
        return Mono.fromCallable(() -> buildCloudEvent(record))
                .flatMap(cloudEvent -> from(domainEventBus.emit(cloudEvent)));
    }

    private Mono<Void> markSent(String outboxId) {
        return outboxRepository.findById(outboxId)
                .flatMap(record -> outboxRepository.save(record.toBuilder()
                        .status(STATUS_SENT)
                        .statusUpdatedAt(Instant.now())
                        .lastError(null)
                        .build()))
                .then();
    }

    private Mono<Void> markPending(String outboxId, Throwable error) {
        return outboxRepository.findById(outboxId)
                .flatMap(record -> outboxRepository.save(record.toBuilder()
                        .status(STATUS_PENDING)
                        .statusUpdatedAt(Instant.now())
                        .lastError(truncateError(error))
                        .build()))
                .then();
    }

    private String truncateError(Throwable error) {
        String message = error == null ? "Unknown relay error" : error.getMessage();
        if (message == null || message.isBlank()) {
            message = error == null ? "Unknown relay error" : error.getClass().getSimpleName();
        }
        return message.length() <= MAX_ERROR_LENGTH ? message : message.substring(0, MAX_ERROR_LENGTH);
    }

    private CloudEvent buildCloudEvent(CatalogOutboxEventDocument record) throws Exception {
        JsonNode payload = objectMapper.readTree(record.getPayload());
        return CloudEventBuilder.v1()
                .withId(record.getId())
                .withSource(URI.create(EVENT_SOURCE))
                .withType(record.getEventType())
                .withTime(OffsetDateTime.now())
                .withData("application/json", JsonCloudEventData.wrap(payload))
                .build();
    }
}
