package pe.com.arka.reports.model.report.gateways;

import pe.com.arka.reports.model.report.SalesOrderProjection;
import pe.com.arka.reports.model.report.SalesOrderStatus;
import pe.com.arka.reports.model.report.events.OrderCreatedReportEvent;
import pe.com.arka.reports.model.report.events.OrderStatusChangedReportEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

public interface ReportsRepository {
    Mono<SalesOrderProjection> upsertOrderCreated(OrderCreatedReportEvent event);
    Mono<SalesOrderProjection> upsertOrderStatusChanged(OrderStatusChangedReportEvent event);
    Flux<SalesOrderProjection> findOrdersCreatedBetween(Instant fromInclusive, Instant toExclusive);
    Flux<SalesOrderProjection> findOrdersCreatedBetweenAndStatus(Instant fromInclusive, Instant toExclusive, SalesOrderStatus status);
}
