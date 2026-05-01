package pe.com.arka.reports.usecase.report;

import pe.com.arka.reports.model.report.exceptions.InvalidReportException;
import pe.com.arka.reports.model.report.gateways.SalesSummaryExportGateway;
import reactor.core.publisher.Mono;

public class GetSalesSummaryExportContentUseCase {

    private final SalesSummaryExportGateway salesSummaryExportGateway;

    public GetSalesSummaryExportContentUseCase(SalesSummaryExportGateway salesSummaryExportGateway) {
        this.salesSummaryExportGateway = salesSummaryExportGateway;
    }

    public Mono<String> execute(String bucketName, String objectKey) {
        if (bucketName == null || bucketName.isBlank()) {
            return Mono.error(new InvalidReportException("El parametro bucket es obligatorio"));
        }
        if (objectKey == null || objectKey.isBlank()) {
            return Mono.error(new InvalidReportException("El parametro key es obligatorio"));
        }
        return salesSummaryExportGateway.loadContent(bucketName.trim(), objectKey.trim());
    }
}
