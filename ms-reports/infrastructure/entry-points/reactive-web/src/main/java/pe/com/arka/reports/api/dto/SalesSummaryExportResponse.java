package pe.com.arka.reports.api.dto;

import pe.com.arka.reports.model.report.SalesSummaryExportResult;

import java.time.Instant;

public record SalesSummaryExportResponse(
        String bucketName,
        String objectKey,
        String location,
        Instant exportedAt
) {

    public static SalesSummaryExportResponse fromDomain(SalesSummaryExportResult result) {
        return new SalesSummaryExportResponse(
                result.bucketName(),
                result.objectKey(),
                result.location(),
                result.exportedAt()
        );
    }
}
