package pe.com.arka.reports.usecase.report;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.reports.model.report.SalesOrderProjection;
import pe.com.arka.reports.model.report.SalesOrderStatus;
import pe.com.arka.reports.model.report.exceptions.InvalidReportException;
import pe.com.arka.reports.model.report.gateways.ReportsRepository;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListSalesOrdersUseCaseTest {

    @InjectMocks
    private ListSalesOrdersUseCase useCase;

    @Mock
    private ReportsRepository reportsRepository;

    @Test
    void shouldListOrdersWithoutStatusFilter() {
        LocalDate from = LocalDate.parse("2026-04-16");
        LocalDate to = LocalDate.parse("2026-04-16");
        ZoneId zone = ZoneId.of("America/Lima");
        Instant fromInstant = from.atStartOfDay(zone).toInstant();
        Instant toExclusive = to.plusDays(1).atStartOfDay(zone).toInstant();
        SalesOrderProjection order = order("order-1", SalesOrderStatus.PENDING);

        when(reportsRepository.findOrdersCreatedBetween(fromInstant, toExclusive)).thenReturn(Flux.just(order));

        StepVerifier.create(useCase.execute(from, to, null, zone))
                .expectNext(order)
                .verifyComplete();

        verify(reportsRepository).findOrdersCreatedBetween(fromInstant, toExclusive);
    }

    @Test
    void shouldListOrdersWithStatusFilter() {
        LocalDate from = LocalDate.parse("2026-04-16");
        LocalDate to = LocalDate.parse("2026-04-16");
        ZoneId zone = ZoneId.of("America/Lima");
        Instant fromInstant = from.atStartOfDay(zone).toInstant();
        Instant toExclusive = to.plusDays(1).atStartOfDay(zone).toInstant();
        SalesOrderProjection order = order("order-1", SalesOrderStatus.CONFIRMED);

        when(reportsRepository.findOrdersCreatedBetweenAndStatus(fromInstant, toExclusive, SalesOrderStatus.CONFIRMED))
                .thenReturn(Flux.just(order));

        StepVerifier.create(useCase.execute(from, to, SalesOrderStatus.CONFIRMED, zone))
                .expectNext(order)
                .verifyComplete();

        verify(reportsRepository).findOrdersCreatedBetweenAndStatus(fromInstant, toExclusive, SalesOrderStatus.CONFIRMED);
    }

    @Test
    void shouldRejectNullZoneId() {
        assertThatThrownBy(() -> useCase.execute(
                LocalDate.parse("2026-04-16"),
                LocalDate.parse("2026-04-16"),
                null,
                null
        ))
                .isInstanceOf(InvalidReportException.class)
                .hasMessage("La zona horaria es obligatoria");
    }

    private SalesOrderProjection order(String orderId, SalesOrderStatus status) {
        return new SalesOrderProjection(
                orderId,
                "cust-1",
                "tester@arka.com",
                "REF-" + orderId,
                new BigDecimal("100.00"),
                status,
                null,
                Instant.parse("2026-04-16T10:00:00Z"),
                Instant.parse("2026-04-16T10:00:00Z")
        );
    }
}
