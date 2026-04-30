package pe.com.arka.reports.usecase.report;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.reports.model.report.SalesOrderProjection;
import pe.com.arka.reports.model.report.SalesOrderStatus;
import pe.com.arka.reports.model.report.events.OrderCreatedReportEvent;
import pe.com.arka.reports.model.report.exceptions.InvalidReportException;
import pe.com.arka.reports.model.report.gateways.ReportsRepository;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterOrderCreatedUseCaseTest {

    @InjectMocks
    private RegisterOrderCreatedUseCase useCase;

    @Mock
    private ReportsRepository reportsRepository;

    @Test
    void shouldRegisterOrderCreatedEvent() {
        OrderCreatedReportEvent event = validEvent();
        SalesOrderProjection projection = projection();

        when(reportsRepository.upsertOrderCreated(event)).thenReturn(Mono.just(projection));

        StepVerifier.create(useCase.execute(event))
                .expectNext(projection)
                .verifyComplete();

        verify(reportsRepository).upsertOrderCreated(event);
    }

    @Test
    void shouldRejectEventWithoutOrderId() {
        assertThatThrownBy(() -> useCase.execute(new OrderCreatedReportEvent(
                "",
                "cust-1",
                "tester@arka.com",
                "REF-1",
                new BigDecimal("100.00"),
                List.of(),
                Instant.parse("2026-04-16T10:00:00Z")
        )))
                .isInstanceOf(InvalidReportException.class)
                .hasMessage("El orderId es obligatorio");
    }

    private OrderCreatedReportEvent validEvent() {
        return new OrderCreatedReportEvent(
                "order-1",
                "cust-1",
                "tester@arka.com",
                "REF-1",
                new BigDecimal("100.00"),
                List.of(),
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
                SalesOrderStatus.PENDING,
                null,
                Instant.parse("2026-04-16T10:00:00Z"),
                Instant.parse("2026-04-16T10:00:00Z")
        );
    }
}
