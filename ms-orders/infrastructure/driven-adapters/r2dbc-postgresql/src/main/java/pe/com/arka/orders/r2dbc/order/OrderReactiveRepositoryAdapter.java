package pe.com.arka.orders.r2dbc.order;

import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import pe.com.arka.orders.model.order.CreateOrderCommand;
import pe.com.arka.orders.model.order.Order;
import pe.com.arka.orders.model.order.OrderHistoryPage;
import pe.com.arka.orders.model.order.OrderItem;
import pe.com.arka.orders.model.order.OrderStatus;
import pe.com.arka.orders.model.order.events.OrderCreatedEvent;
import pe.com.arka.orders.model.order.events.OrderCreatedItemEvent;
import pe.com.arka.orders.model.order.events.OrderStatusChangedEvent;
import pe.com.arka.orders.model.order.exceptions.InvalidOrderTransitionException;
import pe.com.arka.orders.model.order.exceptions.OrderNotFoundException;
import pe.com.arka.orders.model.order.gateways.OrderGateway;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class OrderReactiveRepositoryAdapter implements OrderGateway {

    private static final String OUTBOX_PENDING = "PENDING";
    private static final String AGGREGATE_TYPE = "ORDER";
    private static final String ORDER_CREATED_EVENT = "orders.order-created.v1";
    private static final String ORDER_STATUS_CHANGED_EVENT = "orders.status-changed.v1";
    private static final String DEFAULT_REJECTION_REASON = "INSUFFICIENT_STOCK";

    private final DatabaseClient databaseClient;
    private final TransactionalOperator transactionalOperator;
    private final ObjectMapper objectMapper;

    @Override
    public Mono<Order> createOrder(CreateOrderCommand command) {
        Instant occurredAt = Instant.now();
        OffsetDateTime occurredAtValue = occurredAt.atOffset(ZoneOffset.UTC);
        String orderId = UUID.randomUUID().toString();
        List<OrderItem> items = buildOrderItems(orderId, command);
        Order order = new Order(
                orderId,
                command.customerId(),
                command.customerEmail(),
                command.reference(),
                OrderStatus.PENDING,
                calculateTotal(items),
                items,
                occurredAt,
                occurredAt
        );

        return insertOrder(order, occurredAtValue)
                .then(insertOrderItems(order, occurredAtValue))
                .then(insertOutbox(order, occurredAt, occurredAtValue))
                .thenReturn(order)
                .as(transactionalOperator::transactional);
    }

    @Override
    public Mono<Order> handleStockReserved(String orderId) {
        return changeStatus(orderId, OrderStatus.CONFIRMED, "STOCK_RESERVED");
    }

    @Override
    public Mono<Order> handleStockRejected(String orderId, String reason) {
        String resolvedReason = (reason == null || reason.isBlank()) ? DEFAULT_REJECTION_REASON : reason;
        return changeStatus(orderId, OrderStatus.CANCELLED, resolvedReason);
    }

    @Override
    public Mono<Order> findOrderById(String orderId) {
        return loadOrder(orderId)
                .switchIfEmpty(Mono.error(new OrderNotFoundException(orderId)));
    }

    @Override
    public Mono<OrderHistoryPage> findOrdersByCustomerEmail(String customerEmail, int page, int size) {
        int resolvedPage = Math.max(page, 0);
        int resolvedSize = Math.max(size, 1);
        long offset = (long) resolvedPage * resolvedSize;

        return countOrdersByCustomerEmail(customerEmail)
                .flatMap(totalItems -> findOrderRowsByCustomerEmail(customerEmail, resolvedSize, offset)
                        .concatMap(this::loadOrder)
                        .collectList()
                        .map(orders -> new OrderHistoryPage(
                                resolvedPage,
                                resolvedSize,
                                totalItems,
                                calculateTotalPages(totalItems, resolvedSize),
                                orders
                        )));
    }

    @Override
    public Mono<Order> findOrderByIdAndCustomerEmail(String orderId, String customerEmail) {
        return findOrderRow(orderId, customerEmail)
                .flatMap(this::loadOrder);
    }

    private Mono<Order> changeStatus(String orderId, OrderStatus targetStatus, String reason) {
        Instant occurredAt = Instant.now();
        OffsetDateTime occurredAtValue = occurredAt.atOffset(ZoneOffset.UTC);

        return updateStatus(orderId, targetStatus, occurredAtValue)
                .flatMap(updated -> {
                    if (updated) {
                        return loadOrder(orderId)
                                .flatMap(order -> insertStatusChangedOutbox(order, reason, occurredAt, occurredAtValue)
                                        .thenReturn(order));
                    }
                    return resolveUnchangedTransition(orderId, targetStatus);
                })
                .as(transactionalOperator::transactional);
    }

    private Mono<Boolean> updateStatus(String orderId, OrderStatus targetStatus, OffsetDateTime occurredAtValue) {
        return databaseClient.sql("""
                        UPDATE orders
                        SET status = :status,
                            updated_at = :updatedAt
                        WHERE id = :orderId
                          AND status = 'PENDING'
                        """)
                .bind("status", targetStatus.name())
                .bind("updatedAt", occurredAtValue)
                .bind("orderId", orderId)
                .fetch()
                .rowsUpdated()
                .map(rows -> rows != null && rows > 0);
    }

    private Mono<Order> resolveUnchangedTransition(String orderId, OrderStatus targetStatus) {
        return loadOrder(orderId)
                .switchIfEmpty(Mono.error(new OrderNotFoundException(orderId)))
                .flatMap(order -> {
                    if (order.status() == targetStatus) {
                        return Mono.just(order);
                    }
                    return Mono.error(new InvalidOrderTransitionException(orderId, order.status(), targetStatus));
                });
    }

    private Mono<Void> insertOrder(Order order, OffsetDateTime occurredAtValue) {
        return databaseClient.sql("""
                        INSERT INTO orders (
                            id,
                            customer_id,
                            customer_email,
                            reference,
                            sku,
                            quantity,
                            total_amount,
                            status,
                            created_at,
                            updated_at
                        ) VALUES (
                            :id,
                            :customerId,
                            :customerEmail,
                            :reference,
                            :sku,
                            :quantity,
                            :totalAmount,
                            :status,
                            :createdAt,
                            :updatedAt
                        )
                        """)
                .bind("id", order.id())
                .bind("customerId", order.customerId())
                .bind("customerEmail", order.customerEmail())
                .bind("reference", order.reference())
                .bind("sku", resolveLegacySku(order.items()))
                .bind("quantity", resolveLegacyQuantity(order.items()))
                .bind("totalAmount", order.totalAmount())
                .bind("status", order.status().name())
                .bind("createdAt", occurredAtValue)
                .bind("updatedAt", occurredAtValue)
                .fetch()
                .rowsUpdated()
                .then();
    }

    private Mono<Void> insertOrderItems(Order order, OffsetDateTime occurredAtValue) {
        return Flux.fromIterable(order.items())
                .concatMap(item -> {
                    DatabaseClient.GenericExecuteSpec statement = databaseClient.sql("""
                                    INSERT INTO order_items (
                                        id,
                                        order_id,
                                        product_id,
                                        sku,
                                        product_name,
                                        quantity,
                                        unit_price,
                                        line_total,
                                        created_at
                                    ) VALUES (
                                        :id,
                                        :orderId,
                                        :productId,
                                        :sku,
                                        :productName,
                                        :quantity,
                                        :unitPrice,
                                        :lineTotal,
                                        :createdAt
                                    )
                                    """)
                            .bind("id", item.id())
                            .bind("orderId", item.orderId())
                            .bind("productId", item.productId())
                            .bind("sku", item.sku())
                            .bind("quantity", item.quantity())
                            .bind("unitPrice", item.unitPrice())
                            .bind("lineTotal", item.lineTotal())
                            .bind("createdAt", occurredAtValue);

                    statement = bindNullable(statement, "productName", item.productName(), String.class);
                    return statement.fetch().rowsUpdated();
                })
                .then();
    }

    private Mono<Void> insertOutbox(Order order, Instant occurredAt, OffsetDateTime occurredAtValue) {
        OrderCreatedEvent event = new OrderCreatedEvent(
                order.id(),
                order.customerId(),
                order.customerEmail(),
                order.reference(),
                order.totalAmount(),
                order.items().stream()
                        .map(item -> new OrderCreatedItemEvent(
                                item.productId(),
                                item.sku(),
                                item.productName(),
                                item.quantity(),
                                item.unitPrice(),
                                item.lineTotal()
                        ))
                        .toList(),
                occurredAt
        );

        return insertEventOutbox(order.id(), ORDER_CREATED_EVENT, event, occurredAtValue);
    }

    private Mono<Void> insertStatusChangedOutbox(
            Order order,
            String reason,
            Instant occurredAt,
            OffsetDateTime occurredAtValue
    ) {
        OrderStatusChangedEvent event = new OrderStatusChangedEvent(
                order.id(),
                order.customerId(),
                order.customerEmail(),
                order.reference(),
                order.totalAmount(),
                order.status(),
                reason,
                occurredAt
        );
        return insertEventOutbox(order.id(), ORDER_STATUS_CHANGED_EVENT, event, occurredAtValue);
    }

    private Mono<Void> insertEventOutbox(
            String aggregateId,
            String eventType,
            Object event,
            OffsetDateTime occurredAtValue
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
                        .bind("aggregateType", AGGREGATE_TYPE)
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

    private Mono<Order> loadOrder(String orderId) {
        return findOrderRow(orderId)
                .flatMap(this::loadOrder);
    }

    private Mono<Order> loadOrder(OrderRow row) {
        return findOrderItems(row.id())
                .collectList()
                .map(items -> new Order(
                        row.id(),
                        row.customerId(),
                        row.customerEmail(),
                        row.reference(),
                        row.status(),
                        row.totalAmount(),
                        items,
                        row.createdAt(),
                        row.updatedAt()
                ));
    }

    private Mono<OrderRow> findOrderRow(String orderId) {
        return databaseClient.sql("""
                        SELECT id,
                               customer_id,
                               customer_email,
                               reference,
                               status,
                               total_amount,
                               created_at,
                               updated_at
                        FROM orders
                        WHERE id = :orderId
                        """)
                .bind("orderId", orderId)
                .map((row, metadata) -> new OrderRow(
                        row.get("id", String.class),
                        row.get("customer_id", String.class),
                        row.get("customer_email", String.class),
                        row.get("reference", String.class),
                        OrderStatus.valueOf(row.get("status", String.class)),
                        row.get("total_amount", BigDecimal.class),
                        toInstant(row.get("created_at", LocalDateTime.class)),
                        toInstant(row.get("updated_at", LocalDateTime.class))
                ))
                .one();
    }

    private Mono<OrderRow> findOrderRow(String orderId, String customerEmail) {
        return databaseClient.sql("""
                        SELECT id,
                               customer_id,
                               customer_email,
                               reference,
                               status,
                               total_amount,
                               created_at,
                               updated_at
                        FROM orders
                        WHERE id = :orderId
                          AND customer_email = :customerEmail
                        """)
                .bind("orderId", orderId)
                .bind("customerEmail", customerEmail)
                .map((row, metadata) -> new OrderRow(
                        row.get("id", String.class),
                        row.get("customer_id", String.class),
                        row.get("customer_email", String.class),
                        row.get("reference", String.class),
                        OrderStatus.valueOf(row.get("status", String.class)),
                        row.get("total_amount", BigDecimal.class),
                        toInstant(row.get("created_at", LocalDateTime.class)),
                        toInstant(row.get("updated_at", LocalDateTime.class))
                ))
                .one();
    }

    private Flux<OrderRow> findOrderRowsByCustomerEmail(String customerEmail, int limit, long offset) {
        return databaseClient.sql("""
                        SELECT id,
                               customer_id,
                               customer_email,
                               reference,
                               status,
                               total_amount,
                               created_at,
                               updated_at
                        FROM orders
                        WHERE customer_email = :customerEmail
                        ORDER BY created_at DESC
                        LIMIT :limit
                        OFFSET :offset
                        """)
                .bind("customerEmail", customerEmail)
                .bind("limit", limit)
                .bind("offset", offset)
                .map((row, metadata) -> new OrderRow(
                        row.get("id", String.class),
                        row.get("customer_id", String.class),
                        row.get("customer_email", String.class),
                        row.get("reference", String.class),
                        OrderStatus.valueOf(row.get("status", String.class)),
                        row.get("total_amount", BigDecimal.class),
                        toInstant(row.get("created_at", LocalDateTime.class)),
                        toInstant(row.get("updated_at", LocalDateTime.class))
                ))
                .all();
    }

    private Mono<Long> countOrdersByCustomerEmail(String customerEmail) {
        return databaseClient.sql("""
                        SELECT COUNT(1) AS total
                        FROM orders
                        WHERE customer_email = :customerEmail
                        """)
                .bind("customerEmail", customerEmail)
                .map((row, metadata) -> row.get("total", Long.class))
                .one()
                .map(total -> total == null ? 0L : total);
    }

    private Flux<OrderItem> findOrderItems(String orderId) {
        return databaseClient.sql("""
                        SELECT id,
                               order_id,
                               product_id,
                               sku,
                               product_name,
                               quantity,
                               unit_price,
                               line_total
                        FROM order_items
                        WHERE order_id = :orderId
                        ORDER BY created_at ASC
                        """)
                .bind("orderId", orderId)
                .map((row, metadata) -> new OrderItem(
                        row.get("id", String.class),
                        row.get("order_id", String.class),
                        row.get("product_id", String.class),
                        row.get("sku", String.class),
                        row.get("product_name", String.class),
                        getRequiredInteger(row.get("quantity", Integer.class)),
                        row.get("unit_price", BigDecimal.class),
                        row.get("line_total", BigDecimal.class)
                ))
                .all();
    }

    private List<OrderItem> buildOrderItems(String orderId, CreateOrderCommand command) {
        return command.items().stream()
                .map(item -> {
                    BigDecimal normalizedUnitPrice = normalizeAmount(item.unitPrice());
                    BigDecimal lineTotal = normalizeAmount(normalizedUnitPrice.multiply(BigDecimal.valueOf(item.quantity())));
                    return new OrderItem(
                            UUID.randomUUID().toString(),
                            orderId,
                            item.productId(),
                            item.sku(),
                            item.productName(),
                            item.quantity(),
                            normalizedUnitPrice,
                            lineTotal
                    );
                })
                .toList();
    }

    private BigDecimal calculateTotal(List<OrderItem> items) {
        return items.stream()
                .map(OrderItem::lineTotal)
                .reduce(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), BigDecimal::add);
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private String resolveLegacySku(List<OrderItem> items) {
        return items.size() == 1 ? items.get(0).sku() : "MULTI-ITEM";
    }

    private int resolveLegacyQuantity(List<OrderItem> items) {
        return items.stream().mapToInt(OrderItem::quantity).sum();
    }

    private int getRequiredInteger(Integer value) {
        return value == null ? 0 : value;
    }

    private Instant toInstant(LocalDateTime value) {
        return value == null ? Instant.now() : value.toInstant(ZoneOffset.UTC);
    }

    private int calculateTotalPages(long totalItems, int pageSize) {
        if (totalItems <= 0) {
            return 0;
        }
        return (int) ((totalItems + pageSize - 1) / pageSize);
    }

    private <T> DatabaseClient.GenericExecuteSpec bindNullable(
            DatabaseClient.GenericExecuteSpec statement,
            String parameter,
            T value,
            Class<T> type
    ) {
        return value == null ? statement.bindNull(parameter, type) : statement.bind(parameter, value);
    }

    private record OrderRow(
            String id,
            String customerId,
            String customerEmail,
            String reference,
            OrderStatus status,
            BigDecimal totalAmount,
            Instant createdAt,
            Instant updatedAt
    ) {
    }
}
