package pe.com.arka.reports.mongo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.reports.model.report.SalesOrderStatus;
import pe.com.arka.reports.model.report.events.OrderStatusChangedReportEvent;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportsMongoRepositoryAdapterTest {

    @Mock
    private ReportsMongoRepository repository;

    @InjectMocks
    private ReportsMongoRepositoryAdapter adapter;

    @Test
    void shouldUseTotalAmountFromStatusChangedEventWhenProjectionDoesNotExist() {
        OrderStatusChangedReportEvent event = new OrderStatusChangedReportEvent(
                "order-1",
                "cust-1",
                "pagos@arka.com",
                "PAY-6001",
                new BigDecimal("95000.00"),
                "CONFIRMED",
                "STOCK_RESERVED",
                Instant.parse("2026-04-06T23:17:27Z")
        );

        when(repository.findById("order-1")).thenReturn(Mono.empty());
        when(repository.save(any(SalesOrderProjectionDocument.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(adapter.upsertOrderStatusChanged(event))
                .assertNext(projection -> {
                    org.assertj.core.api.Assertions.assertThat(projection.orderId()).isEqualTo("order-1");
                    org.assertj.core.api.Assertions.assertThat(projection.totalAmount()).isEqualByComparingTo("95000.00");
                    org.assertj.core.api.Assertions.assertThat(projection.status()).isEqualTo(SalesOrderStatus.CONFIRMED);
                })
                .verifyComplete();
    }

    @Test
    void shouldPreserveExistingTotalAmountWhenStatusChangedEventDoesNotIncludeIt() {
        SalesOrderProjectionDocument existing = new SalesOrderProjectionDocument();
        existing.setOrderId("order-2");
        existing.setTotalAmount(new BigDecimal("120000.00"));
        existing.setStatus(SalesOrderStatus.PENDING);
        existing.setCreatedAt(Instant.parse("2026-04-06T23:10:00Z"));

        OrderStatusChangedReportEvent event = new OrderStatusChangedReportEvent(
                "order-2",
                "cust-2",
                "pagos@arka.com",
                "PAY-6002",
                null,
                "CANCELLED",
                "INSUFFICIENT_STOCK",
                Instant.parse("2026-04-06T23:20:00Z")
        );

        when(repository.findById("order-2")).thenReturn(Mono.just(existing));
        when(repository.save(any(SalesOrderProjectionDocument.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(adapter.upsertOrderStatusChanged(event))
                .assertNext(projection -> {
                    org.assertj.core.api.Assertions.assertThat(projection.orderId()).isEqualTo("order-2");
                    org.assertj.core.api.Assertions.assertThat(projection.totalAmount()).isEqualByComparingTo("120000.00");
                    org.assertj.core.api.Assertions.assertThat(projection.status()).isEqualTo(SalesOrderStatus.CANCELLED);
                })
                .verifyComplete();
    }
}
