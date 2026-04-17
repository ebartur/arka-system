package pe.com.arka.reports.usecase.report;

import pe.com.arka.reports.model.report.SalesSummaryExportResult;
import pe.com.arka.reports.model.report.gateways.SalesSummaryExportGateway;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.ZoneId;

public class ExportSalesSummaryUseCase {

    private final GetSalesSummaryUseCase getSalesSummaryUseCase;
    private final SalesSummaryExportGateway salesSummaryExportGateway;

    public ExportSalesSummaryUseCase(
            GetSalesSummaryUseCase getSalesSummaryUseCase,
            SalesSummaryExportGateway salesSummaryExportGateway
    ) {
        this.getSalesSummaryUseCase = getSalesSummaryUseCase;
        this.salesSummaryExportGateway = salesSummaryExportGateway;
    }

    public Mono<SalesSummaryExportResult> execute(LocalDate fromDate, LocalDate toDate, ZoneId zoneId) {
        return getSalesSummaryUseCase.execute(fromDate, toDate, zoneId)
                .flatMap(summary -> salesSummaryExportGateway.export(summary, zoneId));
    }
}
