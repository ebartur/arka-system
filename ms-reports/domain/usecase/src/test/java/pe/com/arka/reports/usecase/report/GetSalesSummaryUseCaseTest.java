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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetSalesSummaryUseCaseTest {

    @InjectMocks
    private GetSalesSummaryUseCase useCase;

    @Mock
    private ReportsRepository reportsRepository;

    @Test
    void shouldBuildSalesSummaryForDateRange() {
        LocalDate from = LocalDate.parse("2026-04-16");
        LocalDate to = LocalDate.parse("2026-04-16");
        ZoneId zone = ZoneId.of("America/Lima");
        Instant fromInstant = from.atStartOfDay(zone).toInstant();
        Instant toExclusive = to.plusDays(1).atStartOfDay(zone).toInstant();

        when(reportsRepository.findOrdersCreatedBetween(fromInstant, toExclusive)).thenReturn(Flux.just(
                order("order-1", SalesOrderStatus.PENDING, "100.00"),
                order("order-2", SalesOrderStatus.CONFIRMED, "200.00"),
                order("order-3", SalesOrderStatus.CONFIRMED, "300.00"),
                order("order-4", SalesOrderStatus.CANCELLED, "400.00")
        ));

        StepVerifier.create(useCase.execute(from, to, zone))
                .assertNext(summary -> {
                    org.assertj.core.api.Assertions.assertThat(summary.totalOrders()).isEqualTo(4);
                    org.assertj.core.api.Assertions.assertThat(summary.pendingOrders()).isEqualTo(1);
                    org.assertj.core.api.Assertions.assertThat(summary.confirmedOrders()).isEqualTo(2);
                    org.assertj.core.api.Assertions.assertThat(summary.cancelledOrders()).isEqualTo(1);
                    org.assertj.core.api.Assertions.assertThat(summary.grossRequestedAmount()).isEqualByComparingTo("1000.00");
                    org.assertj.core.api.Assertions.assertThat(summary.confirmedRevenue()).isEqualByComparingTo("500.00");
                    org.assertj.core.api.Assertions.assertThat(summary.averageConfirmedTicket()).isEqualByComparingTo("250.00");
                })
                .verifyComplete();
    }

    @Test
    void shouldRejectInvalidDateRange() {
        assertThatThrownBy(() -> useCase.execute(
                LocalDate.parse("2026-04-17"),
                LocalDate.parse("2026-04-16"),
                ZoneId.of("America/Lima")
        ))
                .isInstanceOf(InvalidReportException.class)
                .hasMessage("La fecha from no puede ser mayor que to");
    }

    private SalesOrderProjection order(String orderId, SalesOrderStatus status, String amount) {
        return new SalesOrderProjection(
                orderId,
                "cust-1",
                "tester@arka.com",
                "REF-" + orderId,
                new BigDecimal(amount),
                status,
                null,
                Instant.parse("2026-04-16T10:00:00Z"),
                Instant.parse("2026-04-16T10:00:00Z")
        );
    }
}
