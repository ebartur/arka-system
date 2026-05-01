package pe.com.arka.reports.model.report.gateways;

import pe.com.arka.reports.model.report.SalesSummary;
import pe.com.arka.reports.model.report.SalesSummaryExportResult;
import reactor.core.publisher.Mono;

import java.time.ZoneId;

public interface SalesSummaryExportGateway {
    Mono<SalesSummaryExportResult> export(SalesSummary summary, ZoneId zoneId);
    Mono<String> loadContent(String bucketName, String objectKey);
}
