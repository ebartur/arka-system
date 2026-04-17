package pe.com.arka.reports.model.report;

import java.time.Instant;

public record SalesSummaryExportResult(
        String bucketName,
        String objectKey,
        String location,
        Instant exportedAt
) {
}
