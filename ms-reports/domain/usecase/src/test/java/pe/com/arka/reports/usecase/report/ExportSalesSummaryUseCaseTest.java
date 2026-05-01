package pe.com.arka.reports.usecase.report;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.reports.model.report.SalesSummary;
import pe.com.arka.reports.model.report.SalesSummaryExportResult;
import pe.com.arka.reports.model.report.gateways.SalesSummaryExportGateway;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExportSalesSummaryUseCaseTest {

    @InjectMocks
    private ExportSalesSummaryUseCase useCase;

    @Mock
    private GetSalesSummaryUseCase getSalesSummaryUseCase;

    @Mock
    private SalesSummaryExportGateway salesSummaryExportGateway;

    @Test
    void shouldExportGeneratedSummary() {
        LocalDate from = LocalDate.parse("2026-04-16");
        LocalDate to = LocalDate.parse("2026-04-16");
        ZoneId zone = ZoneId.of("America/Lima");
        SalesSummary summary = new SalesSummary(
                from,
                to,
                1,
                0,
                1,
                0,
                new BigDecimal("100.00"),
                new BigDecimal("100.00"),
                new BigDecimal("100.00")
        );
        SalesSummaryExportResult result = new SalesSummaryExportResult(
                "arka-reports-exports",
                "sales-summary/America-Lima/2026-04-16_to_2026-04-16.json",
                "s3://arka-reports-exports/report.json",
                "http://localhost:4566/report.json",
                "http://localhost:8094/report-viewer.html",
                Instant.parse("2026-04-16T10:00:00Z")
        );

        when(getSalesSummaryUseCase.execute(from, to, zone)).thenReturn(Mono.just(summary));
        when(salesSummaryExportGateway.export(summary, zone)).thenReturn(Mono.just(result));

        StepVerifier.create(useCase.execute(from, to, zone))
                .expectNext(result)
                .verifyComplete();

        verify(salesSummaryExportGateway).export(summary, zone);
    }
}
