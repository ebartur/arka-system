package pe.com.arka.reports.usecase.report;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.reports.model.report.SalesOrderProjection;
import pe.com.arka.reports.model.report.SalesOrderStatus;
import pe.com.arka.reports.model.report.events.OrderStatusChangedReportEvent;
import pe.com.arka.reports.model.report.exceptions.InvalidReportException;
import pe.com.arka.reports.model.report.gateways.ReportsRepository;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterOrderStatusChangedUseCaseTest {

    @InjectMocks
    private RegisterOrderStatusChangedUseCase useCase;

    @Mock
    private ReportsRepository reportsRepository;

    @Test
    void shouldRegisterOrderStatusChangedEvent() {
        OrderStatusChangedReportEvent event = validEvent();
        SalesOrderProjection projection = projection();

        when(reportsRepository.upsertOrderStatusChanged(event)).thenReturn(Mono.just(projection));

        StepVerifier.create(useCase.execute(event))
                .expectNext(projection)
                .verifyComplete();

        verify(reportsRepository).upsertOrderStatusChanged(event);
    }

    @Test
    void shouldRejectEventWithoutStatus() {
        assertThatThrownBy(() -> useCase.execute(new OrderStatusChangedReportEvent(
                "order-1",
                "cust-1",
                "tester@arka.com",
                "REF-1",
                new BigDecimal("100.00"),
                "",
                null,
                Instant.parse("2026-04-16T10:00:00Z")
        )))
                .isInstanceOf(InvalidReportException.class)
                .hasMessage("El status es obligatorio");
    }

    private OrderStatusChangedReportEvent validEvent() {
        return new OrderStatusChangedReportEvent(
                "order-1",
                "cust-1",
                "tester@arka.com",
                "REF-1",
                new BigDecimal("100.00"),
                "CONFIRMED",
                "STOCK_RESERVED",
                Instant.parse("2026-04-16T10:00:00Z")
        );
    }

    private SalesOrderProjection projection() {
        return new SalesOrderProjection(
                "order-1",
                "cust-1",
                "tester@arka.com",
                "REF-1",
                new BigDecimal("100.00"),
                SalesOrderStatus.CONFIRMED,
                "STOCK_RESERVED",
                Instant.parse("2026-04-16T10:00:00Z"),
                Instant.parse("2026-04-16T10:00:00Z")
        );
    }
}
