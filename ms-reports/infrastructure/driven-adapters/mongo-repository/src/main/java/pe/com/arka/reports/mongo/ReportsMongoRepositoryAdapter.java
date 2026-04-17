package pe.com.arka.reports.mongo;

import org.springframework.stereotype.Repository;
import pe.com.arka.reports.model.report.SalesOrderProjection;
import pe.com.arka.reports.model.report.SalesOrderStatus;
import pe.com.arka.reports.model.report.events.OrderCreatedReportEvent;
import pe.com.arka.reports.model.report.events.OrderStatusChangedReportEvent;
import pe.com.arka.reports.model.report.gateways.ReportsRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@Repository
public class ReportsMongoRepositoryAdapter implements ReportsRepository {

    private final ReportsMongoRepository repository;

    public ReportsMongoRepositoryAdapter(ReportsMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<SalesOrderProjection> upsertOrderCreated(OrderCreatedReportEvent event) {
        return repository.findById(event.orderId())
                .defaultIfEmpty(new SalesOrderProjectionDocument())
                .map(document -> mergeOrderCreated(document, event))
                .flatMap(repository::save)
                .map(this::toDomain);
    }

    @Override
    public Mono<SalesOrderProjection> upsertOrderStatusChanged(OrderStatusChangedReportEvent event) {
        return repository.findById(event.orderId())
                .defaultIfEmpty(new SalesOrderProjectionDocument())
                .map(document -> mergeStatusChanged(document, event))
                .flatMap(repository::save)
                .map(this::toDomain);
    }

    @Override
    public Flux<SalesOrderProjection> findOrdersCreatedBetween(Instant fromInclusive, Instant toExclusive) {
        return repository.findAllByCreatedAtBetweenOrderByCreatedAtDesc(fromInclusive, toExclusive)
                .map(this::toDomain);
    }

    @Override
    public Flux<SalesOrderProjection> findOrdersCreatedBetweenAndStatus(Instant fromInclusive, Instant toExclusive, SalesOrderStatus status) {
        return repository.findAllByCreatedAtBetweenAndStatusOrderByCreatedAtDesc(
                        fromInclusive,
                        toExclusive,
                        status
                )
                .map(this::toDomain);
    }

    private SalesOrderProjectionDocument mergeOrderCreated(SalesOrderProjectionDocument document, OrderCreatedReportEvent event) {
        Instant occurredAt = event.occurredAt() == null ? Instant.now() : event.occurredAt();
        document.setOrderId(event.orderId());
        document.setCustomerId(prefer(event.customerId(), document.getCustomerId()));
        document.setCustomerEmail(prefer(event.customerEmail(), document.getCustomerEmail()));
        document.setReference(prefer(event.reference(), document.getReference()));
        document.setTotalAmount(normalize(event.totalAmount()));
        if (document.getStatus() == null) {
            document.setStatus(SalesOrderStatus.PENDING);
        }
        document.setCreatedAt(occurredAt);
        document.setUpdatedAt(occurredAt);
        return document;
    }

    private SalesOrderProjectionDocument mergeStatusChanged(SalesOrderProjectionDocument document, OrderStatusChangedReportEvent event) {
        Instant occurredAt = event.occurredAt() == null ? Instant.now() : event.occurredAt();
        document.setOrderId(event.orderId());
        document.setCustomerId(prefer(event.customerId(), document.getCustomerId()));
        document.setCustomerEmail(prefer(event.customerEmail(), document.getCustomerEmail()));
        document.setReference(prefer(event.reference(), document.getReference()));
        document.setStatus(resolveStatus(event.status()));
        document.setStatusReason(event.reason());
        if (event.totalAmount() != null) {
            document.setTotalAmount(normalize(event.totalAmount()));
        } else if (document.getTotalAmount() == null) {
            document.setTotalAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }
        if (document.getCreatedAt() == null) {
            document.setCreatedAt(occurredAt);
        }
        document.setUpdatedAt(occurredAt);
        return document;
    }

    private SalesOrderProjection toDomain(SalesOrderProjectionDocument document) {
        return new SalesOrderProjection(
                document.getOrderId(),
                document.getCustomerId(),
                document.getCustomerEmail(),
                document.getReference(),
                normalize(document.getTotalAmount()),
                document.getStatus(),
                document.getStatusReason(),
                document.getCreatedAt(),
                document.getUpdatedAt()
        );
    }

    private SalesOrderStatus resolveStatus(String value) {
        if (value == null || value.isBlank()) {
            return SalesOrderStatus.PENDING;
        }
        return switch (value.trim().toUpperCase()) {
            case "CONFIRMED" -> SalesOrderStatus.CONFIRMED;
            case "CANCELLED" -> SalesOrderStatus.CANCELLED;
            default -> SalesOrderStatus.PENDING;
        };
    }

    private String prefer(String candidate, String fallback) {
        return candidate == null || candidate.isBlank() ? fallback : candidate;
    }

    private BigDecimal normalize(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : value.setScale(2, RoundingMode.HALF_UP);
    }
}
