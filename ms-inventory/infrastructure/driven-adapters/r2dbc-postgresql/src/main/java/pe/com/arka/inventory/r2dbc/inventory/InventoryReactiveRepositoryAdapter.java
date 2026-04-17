package pe.com.arka.inventory.r2dbc.inventory;

import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import pe.com.arka.inventory.model.inventory.LowStockTriggerReason;
import pe.com.arka.inventory.model.inventory.CatalogProductRegistrationCommand;
import pe.com.arka.inventory.model.inventory.OrderStockReservationCommand;
import pe.com.arka.inventory.model.inventory.OrderStockReservationItem;
import pe.com.arka.inventory.model.inventory.OrderStockReservationResult;
import pe.com.arka.inventory.model.inventory.Product;
import pe.com.arka.inventory.model.inventory.StockAdjustmentCommand;
import pe.com.arka.inventory.model.inventory.StockAdjustmentResult;
import pe.com.arka.inventory.model.inventory.StockMovementType;
import pe.com.arka.inventory.model.inventory.events.InventoryLowStockAlertEvent;
import pe.com.arka.inventory.model.inventory.events.InventoryStockAdjustedEvent;
import pe.com.arka.inventory.model.inventory.events.StockRejectedEvent;
import pe.com.arka.inventory.model.inventory.events.StockReservedEvent;
import pe.com.arka.inventory.model.inventory.exceptions.InsufficientStockException;
import pe.com.arka.inventory.model.inventory.exceptions.ProductNotFoundException;
import pe.com.arka.inventory.model.inventory.gateways.InventoryGateway;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class InventoryReactiveRepositoryAdapter implements InventoryGateway {

    private static final String OUTBOX_PENDING = "PENDING";
    private static final String AGGREGATE_TYPE = "PRODUCT";
    private static final String ORDER_AGGREGATE_TYPE = "ORDER_PROCESS";
    private static final String STOCK_ADJUSTED_EVENT = "inventory.stock-adjusted.v1";
    private static final String LOW_STOCK_ALERT_EVENT = "inventory.low-stock.v1";
    private static final String STOCK_RESERVED_EVENT = "inventory.stock-reserved.v1";
    private static final String STOCK_REJECTED_EVENT = "inventory.stock-rejected.v1";
    private static final String ORDER_RESERVATION_REASON = "order-reserved";
    private static final String PRODUCT_NOT_FOUND_REASON = "PRODUCT_NOT_FOUND";
    private static final String INSUFFICIENT_STOCK_REASON = "INSUFFICIENT_STOCK";
    private static final String RESERVED_STATUS = "RESERVED";
    private static final String REJECTED_STATUS = "REJECTED";

    private final DatabaseClient databaseClient;
    private final TransactionalOperator transactionalOperator;
    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> registerCatalogProduct(CatalogProductRegistrationCommand command) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return databaseClient.sql("""
                        INSERT INTO products (
                            id,
                            sku,
                            name,
                            price,
                            stock,
                            minimum_threshold,
                            alert_sent,
                            created_at,
                            updated_at
                        ) VALUES (
                            :id,
                            :sku,
                            :name,
                            :price,
                            :stock,
                            :minimumThreshold,
                            FALSE,
                            :createdAt,
                            :updatedAt
                        )
                        ON CONFLICT (id) DO UPDATE
                        SET sku = EXCLUDED.sku,
                            name = EXCLUDED.name,
                            price = EXCLUDED.price,
                            updated_at = EXCLUDED.updated_at
                        """)
                .bind("id", command.productId())
                .bind("sku", command.sku())
                .bind("name", command.name())
                .bind("price", command.price())
                .bind("stock", command.initialStock())
                .bind("minimumThreshold", 10)
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .fetch()
                .rowsUpdated()
                .then();
    }

    @Override
    public Mono<Product> getProductById(String productId) {
        return databaseClient.sql("""
                        SELECT id,
                               sku,
                               name,
                               price,
                               stock,
                               minimum_threshold,
                               alert_sent,
                               created_at,
                               updated_at
                        FROM products
                        WHERE id = :productId
                        """)
                .bind("productId", productId)
                .map((row, metadata) -> new Product(
                        row.get("id", String.class),
                        row.get("sku", String.class),
                        row.get("name", String.class),
                        row.get("price", java.math.BigDecimal.class),
                        getRequiredInteger(row.get("stock", Integer.class)),
                        getRequiredInteger(row.get("minimum_threshold", Integer.class)),
                        getRequiredBoolean(row.get("alert_sent", Boolean.class)),
                        toInstant(row.get("created_at", OffsetDateTime.class)),
                        toInstant(row.get("updated_at", OffsetDateTime.class))
                ))
                .one()
                .switchIfEmpty(Mono.error(new ProductNotFoundException(productId)));
    }

    @Override
    public Mono<StockAdjustmentResult> adjustStock(StockAdjustmentCommand command) {
        Instant occurredAt = Instant.now();
        OffsetDateTime occurredAtValue = occurredAt.atOffset(ZoneOffset.UTC);

        return updateProductStock(command, occurredAt, occurredAtValue)
                .switchIfEmpty(resolveFailedUpdate(command))
                .flatMap(result -> insertStockHistory(command, result, occurredAtValue)
                        .then(insertOutbox(command, result, occurredAt, occurredAtValue))
                        .then(insertLowStockAlertOutbox(command, result, occurredAt, occurredAtValue))
                        .thenReturn(result))
                .as(transactionalOperator::transactional);
    }

    @Override
    public Mono<OrderStockReservationResult> reserveStockForOrder(OrderStockReservationCommand command) {
        Instant occurredAt = Instant.now();
        OffsetDateTime occurredAtValue = occurredAt.atOffset(ZoneOffset.UTC);
        List<AggregatedReservationItem> aggregatedItems = aggregateReservationItems(command.items());

        return findProcessedOrderReservation(command.orderId())
                .switchIfEmpty(processOrderReservation(command, aggregatedItems, occurredAt, occurredAtValue))
                .as(transactionalOperator::transactional);
    }

    private Mono<OrderStockReservationResult> processOrderReservation(
            OrderStockReservationCommand command,
            List<AggregatedReservationItem> items,
            Instant occurredAt,
            OffsetDateTime occurredAtValue
    ) {
        return lockProducts(items)
                .collectList()
                .flatMap(lockedProducts -> {
                    ReservationFailure failure = resolveReservationFailure(items, lockedProducts);
                    if (failure != null) {
                        OrderStockReservationResult result = new OrderStockReservationResult(
                                command.orderId(),
                                false,
                                failure.reason(),
                                occurredAt
                        );
                        return insertProcessedOrderEvent(result, occurredAtValue)
                                .then(insertOrderSagaOutbox(result, occurredAtValue))
                                .thenReturn(result);
                    }
                    return applySuccessfulReservation(command, items, lockedProducts, occurredAt, occurredAtValue);
                });
    }

    private Mono<OrderStockReservationResult> applySuccessfulReservation(
            OrderStockReservationCommand command,
            List<AggregatedReservationItem> items,
            List<LockedProductRow> lockedProducts,
            Instant occurredAt,
            OffsetDateTime occurredAtValue
    ) {
        Map<String, LockedProductRow> lockedProductsById = new LinkedHashMap<>();
        for (LockedProductRow row : lockedProducts) {
            lockedProductsById.put(row.id(), row);
        }

        return Flux.fromIterable(items)
                .concatMap(item -> {
                    LockedProductRow product = lockedProductsById.get(item.productId());
                    int previousStock = product.stock();
                    int currentStock = previousStock - item.quantity();
                    boolean lowStock = currentStock <= product.minimumThreshold();
                    boolean lowStockAlertTriggered = lowStock && !product.alertSent();
                    StockAdjustmentCommand stockCommand = new StockAdjustmentCommand(
                            item.productId(),
                            -item.quantity(),
                            ORDER_RESERVATION_REASON,
                            command.reference()
                    );
                    StockAdjustmentResult adjustmentResult = new StockAdjustmentResult(
                            product.id(),
                            product.sku(),
                            product.name(),
                            previousStock,
                            currentStock,
                            product.minimumThreshold(),
                            lowStock,
                            lowStockAlertTriggered,
                            -item.quantity(),
                            ORDER_RESERVATION_REASON,
                            command.reference(),
                            StockMovementType.DECREASE,
                            occurredAt
                    );

                    return updateLockedProductStock(product.id(), currentStock, occurredAtValue)
                            .then(insertStockHistory(stockCommand, adjustmentResult, occurredAtValue))
                            .then(insertOutbox(stockCommand, adjustmentResult, occurredAt, occurredAtValue))
                            .then(insertLowStockAlertOutbox(stockCommand, adjustmentResult, occurredAt, occurredAtValue));
                })
                .then(Mono.defer(() -> {
                    OrderStockReservationResult result = new OrderStockReservationResult(
                            command.orderId(),
                            true,
                            null,
                            occurredAt
                    );
                    return insertProcessedOrderEvent(result, occurredAtValue)
                            .then(insertOrderSagaOutbox(result, occurredAtValue))
                            .thenReturn(result);
                }));
    }

    private Mono<StockAdjustmentResult> updateProductStock(
            StockAdjustmentCommand command,
            Instant occurredAt,
            OffsetDateTime occurredAtValue
    ) {
        return databaseClient.sql("""
                        WITH updated_product AS (
                            UPDATE products
                            SET stock = stock + :delta,
                                updated_at = :occurredAt,
                                alert_sent = CASE
                                    WHEN stock + :delta > minimum_threshold THEN FALSE
                                    ELSE alert_sent
                                END
                            WHERE id = :productId
                              AND stock + :delta >= 0
                            RETURNING id,
                                      sku,
                                      name,
                                      minimum_threshold,
                                      stock - :delta AS previous_stock,
                                      stock AS current_stock,
                                      alert_sent AS current_alert_sent
                        )
                        SELECT id,
                               sku,
                               name,
                               minimum_threshold,
                               previous_stock,
                               current_stock,
                               CASE
                                   WHEN current_stock <= minimum_threshold THEN TRUE
                                   ELSE FALSE
                               END AS low_stock,
                               CASE
                                   WHEN :delta < 0
                                       AND current_stock <= minimum_threshold
                                       AND current_alert_sent = FALSE
                                   THEN TRUE
                                   ELSE FALSE
                               END AS low_stock_alert_triggered
                        FROM updated_product
                        """)
                .bind("delta", command.delta())
                .bind("occurredAt", occurredAtValue)
                .bind("productId", command.productId())
                .map((row, metadata) -> new StockAdjustmentResult(
                        row.get("id", String.class),
                        row.get("sku", String.class),
                        row.get("name", String.class),
                        getRequiredInteger(row.get("previous_stock", Integer.class)),
                        getRequiredInteger(row.get("current_stock", Integer.class)),
                        getRequiredInteger(row.get("minimum_threshold", Integer.class)),
                        getRequiredBoolean(row.get("low_stock", Boolean.class)),
                        getRequiredBoolean(row.get("low_stock_alert_triggered", Boolean.class)),
                        command.delta(),
                        command.reason(),
                        command.reference(),
                        command.delta() > 0 ? StockMovementType.INCREASE : StockMovementType.DECREASE,
                        occurredAt
                ))
                .one();
    }

    private Mono<StockAdjustmentResult> resolveFailedUpdate(StockAdjustmentCommand command) {
        return databaseClient.sql("""
                        SELECT COUNT(1) AS total
                        FROM products
                        WHERE id = :productId
                        """)
                .bind("productId", command.productId())
                .map((row, metadata) -> row.get("total", Long.class))
                .one()
                .flatMap(total -> {
                    if (total != null && total > 0) {
                        return Mono.error(new InsufficientStockException(command.productId(), command.delta()));
                    }
                    return Mono.error(new ProductNotFoundException(command.productId()));
                });
    }

    private Mono<Void> insertLowStockAlertOutbox(
            StockAdjustmentCommand command,
            StockAdjustmentResult result,
            Instant occurredAt,
            OffsetDateTime occurredAtValue
    ) {
        if (!result.lowStockAlertTriggered()) {
            return Mono.empty();
        }

        InventoryLowStockAlertEvent event = new InventoryLowStockAlertEvent(
                result.productId(),
                result.sku(),
                result.productName(),
                result.currentStock(),
                result.minimumThreshold(),
                resolveLowStockTriggerReason(command.reason()),
                command.reference(),
                occurredAt
        );

        return insertEventOutbox(result.productId(), LOW_STOCK_ALERT_EVENT, event, occurredAtValue)
                .then(markLowStockAlertAsSent(result.productId()));
    }

    private Mono<Void> insertStockHistory(
            StockAdjustmentCommand command,
            StockAdjustmentResult result,
            OffsetDateTime occurredAtValue
    ) {
        DatabaseClient.GenericExecuteSpec statement = databaseClient.sql("""
                        INSERT INTO stock_history (
                            id,
                            product_id,
                            delta,
                            previous_stock,
                            new_stock,
                            reason,
                            reference,
                            occurred_at
                        ) VALUES (
                            :id,
                            :productId,
                            :delta,
                            :previousStock,
                            :newStock,
                            :reason,
                            :reference,
                            :occurredAt
                        )
                        """)
                .bind("id", UUID.randomUUID().toString())
                .bind("productId", result.productId())
                .bind("delta", command.delta())
                .bind("previousStock", result.previousStock())
                .bind("newStock", result.currentStock())
                .bind("reason", command.reason())
                .bind("occurredAt", occurredAtValue);

        statement = bindNullable(statement, "reference", command.reference(), String.class);
        return statement.fetch().rowsUpdated().then();
    }

    private Mono<Void> insertOutbox(
            StockAdjustmentCommand command,
            StockAdjustmentResult result,
            Instant occurredAt,
            OffsetDateTime occurredAtValue
    ) {
        InventoryStockAdjustedEvent event = new InventoryStockAdjustedEvent(
                result.productId(),
                result.sku(),
                result.previousStock(),
                result.currentStock(),
                command.delta(),
                command.reason(),
                command.reference(),
                occurredAt
        );

        return insertEventOutbox(result.productId(), STOCK_ADJUSTED_EVENT, event, occurredAtValue);
    }

    private Mono<Void> insertOrderSagaOutbox(
            OrderStockReservationResult result,
            OffsetDateTime occurredAtValue
    ) {
        Object event = result.reserved()
                ? new StockReservedEvent(result.orderId(), result.occurredAt())
                : new StockRejectedEvent(result.orderId(), result.reason(), result.occurredAt());

        return insertEventOutbox(
                result.orderId(),
                result.reserved() ? STOCK_RESERVED_EVENT : STOCK_REJECTED_EVENT,
                event,
                occurredAtValue,
                ORDER_AGGREGATE_TYPE
        );
    }

    private Mono<OrderStockReservationResult> findProcessedOrderReservation(String orderId) {
        return databaseClient.sql("""
                        SELECT order_id,
                               status,
                               reason,
                               occurred_at
                        FROM processed_order_events
                        WHERE order_id = :orderId
                        """)
                .bind("orderId", orderId)
                .map((row, metadata) -> {
                    String status = row.get("status", String.class);
                    return new OrderStockReservationResult(
                            row.get("order_id", String.class),
                            RESERVED_STATUS.equals(status),
                            row.get("reason", String.class),
                            toInstant(row.get("occurred_at", OffsetDateTime.class))
                    );
                })
                .one();
    }

    private Mono<Void> insertProcessedOrderEvent(
            OrderStockReservationResult result,
            OffsetDateTime occurredAtValue
    ) {
        DatabaseClient.GenericExecuteSpec statement = databaseClient.sql("""
                        INSERT INTO processed_order_events (
                            order_id,
                            status,
                            reason,
                            occurred_at
                        ) VALUES (
                            :orderId,
                            :status,
                            :reason,
                            :occurredAt
                        )
                        """)
                .bind("orderId", result.orderId())
                .bind("status", result.reserved() ? RESERVED_STATUS : REJECTED_STATUS)
                .bind("occurredAt", occurredAtValue);

        statement = bindNullable(statement, "reason", result.reason(), String.class);
        return statement.fetch().rowsUpdated().then();
    }

    private Flux<LockedProductRow> lockProducts(List<AggregatedReservationItem> items) {
        return Flux.fromIterable(items)
                .concatMap(item -> databaseClient.sql("""
                                SELECT id,
                                       sku,
                                       name,
                                       stock,
                                       minimum_threshold,
                                       alert_sent
                                FROM products
                                WHERE id = :productId
                                FOR UPDATE
                                """)
                        .bind("productId", item.productId())
                        .map((row, metadata) -> new LockedProductRow(
                                row.get("id", String.class),
                                row.get("sku", String.class),
                                row.get("name", String.class),
                                getRequiredInteger(row.get("stock", Integer.class)),
                                getRequiredInteger(row.get("minimum_threshold", Integer.class)),
                                getRequiredBoolean(row.get("alert_sent", Boolean.class))
                        ))
                        .one()
                        .flux());
    }

    private ReservationFailure resolveReservationFailure(
            List<AggregatedReservationItem> items,
            List<LockedProductRow> lockedProducts
    ) {
        Map<String, LockedProductRow> lockedProductsById = new LinkedHashMap<>();
        for (LockedProductRow row : lockedProducts) {
            lockedProductsById.put(row.id(), row);
        }

        for (AggregatedReservationItem item : items) {
            LockedProductRow product = lockedProductsById.get(item.productId());
            if (product == null) {
                return new ReservationFailure(PRODUCT_NOT_FOUND_REASON);
            }
            if (product.stock() < item.quantity()) {
                return new ReservationFailure(INSUFFICIENT_STOCK_REASON);
            }
        }
        return null;
    }

    private Mono<Void> updateLockedProductStock(
            String productId,
            int newStock,
            OffsetDateTime occurredAtValue
    ) {
        return databaseClient.sql("""
                        UPDATE products
                        SET stock = :newStock,
                            updated_at = :occurredAt,
                            alert_sent = CASE
                                WHEN :newStock > minimum_threshold THEN FALSE
                                ELSE alert_sent
                            END
                        WHERE id = :productId
                        """)
                .bind("newStock", newStock)
                .bind("occurredAt", occurredAtValue)
                .bind("productId", productId)
                .fetch()
                .rowsUpdated()
                .then();
    }

    private List<AggregatedReservationItem> aggregateReservationItems(List<OrderStockReservationItem> items) {
        Map<String, AggregatedReservationItem> aggregatedItems = new LinkedHashMap<>();
        for (OrderStockReservationItem item : items) {
            AggregatedReservationItem current = aggregatedItems.get(item.productId());
            if (current == null) {
                aggregatedItems.put(item.productId(), new AggregatedReservationItem(
                        item.productId(),
                        item.sku(),
                        item.productName(),
                        item.quantity()
                ));
            } else {
                aggregatedItems.put(item.productId(), new AggregatedReservationItem(
                        current.productId(),
                        current.sku(),
                        current.productName(),
                        current.quantity() + item.quantity()
                ));
            }
        }
        return new ArrayList<>(aggregatedItems.values());
    }

    private <T> DatabaseClient.GenericExecuteSpec bindNullable(
            DatabaseClient.GenericExecuteSpec statement,
            String parameter,
            T value,
            Class<T> type
    ) {
        return value == null ? statement.bindNull(parameter, type) : statement.bind(parameter, value);
    }

    private int getRequiredInteger(Integer value) {
        return value == null ? 0 : value;
    }

    private boolean getRequiredBoolean(Boolean value) {
        return Boolean.TRUE.equals(value);
    }

    private Instant toInstant(OffsetDateTime value) {
        return value == null ? Instant.now() : value.toInstant();
    }

    private Mono<Void> insertEventOutbox(
            String aggregateId,
            String eventType,
            Object event,
            OffsetDateTime occurredAtValue
    ) {
        return insertEventOutbox(aggregateId, eventType, event, occurredAtValue, AGGREGATE_TYPE);
    }

    private Mono<Void> insertEventOutbox(
            String aggregateId,
            String eventType,
            Object event,
            OffsetDateTime occurredAtValue,
            String aggregateType
    ) {
        return Mono.fromCallable(() -> objectMapper.writeValueAsString(event))
                .onErrorMap(error -> new IllegalStateException("No se pudo serializar el evento de outbox", error))
                .flatMap(payload -> databaseClient.sql("""
                                INSERT INTO outbox_events (
                                    id,
                                    aggregate_type,
                                    aggregate_id,
                                    event_type,
                                    payload,
                                    status,
                                    occurred_at,
                                    status_updated_at,
                                    attempt_count,
                                    last_error
                                ) VALUES (
                                    :id,
                                    :aggregateType,
                                    :aggregateId,
                                    :eventType,
                                    CAST(:payload AS jsonb),
                                    :status,
                                    :occurredAt,
                                    :statusUpdatedAt,
                                    :attemptCount,
                                    :lastError
                                )
                                """)
                        .bind("id", UUID.randomUUID().toString())
                        .bind("aggregateType", aggregateType)
                        .bind("aggregateId", aggregateId)
                        .bind("eventType", eventType)
                        .bind("payload", payload)
                        .bind("status", OUTBOX_PENDING)
                        .bind("occurredAt", occurredAtValue)
                        .bind("statusUpdatedAt", occurredAtValue)
                        .bind("attemptCount", 0)
                        .bindNull("lastError", String.class)
                        .fetch()
                        .rowsUpdated()
                        .then());
    }

    private Mono<Void> markLowStockAlertAsSent(String productId) {
        return databaseClient.sql("""
                        UPDATE products
                        SET alert_sent = TRUE
                        WHERE id = :productId
                        """)
                .bind("productId", productId)
                .fetch()
                .rowsUpdated()
                .then();
    }

    private LowStockTriggerReason resolveLowStockTriggerReason(String reason) {
        String normalizedReason = reason == null ? "" : reason.trim().toLowerCase();
        if (normalizedReason.contains("order") || normalizedReason.contains("reserve")) {
            return LowStockTriggerReason.ORDER_RESERVATION;
        }
        return LowStockTriggerReason.MANUAL_ADJUSTMENT;
    }

    private record LockedProductRow(
            String id,
            String sku,
            String name,
            int stock,
            int minimumThreshold,
            boolean alertSent
    ) {
    }

    private record AggregatedReservationItem(
            String productId,
            String sku,
            String productName,
            int quantity
    ) {
    }

    private record ReservationFailure(String reason) {
    }
}
