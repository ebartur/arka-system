package pe.com.arka.reports.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.arka.reports.model.report.SalesSummaryExportResult;

import java.time.Instant;

@Schema(description = "Resultado de exportacion del resumen comercial")
public record SalesSummaryExportResponse(
        @Schema(example = "arka-reports-exports")
        String bucketName,
        @Schema(example = "sales-summary/America-Lima/2026-04-23_to_2026-04-23.json")
        String objectKey,
        @Schema(example = "s3://arka-reports-exports/sales-summary/America-Lima/2026-04-23_to_2026-04-23.json")
        String location,
        @Schema(example = "http://localhost:4566/arka-reports-exports/sales-summary/America-Lima/2026-04-23_to_2026-04-23.json")
        String downloadUrl,
        @Schema(example = "http://localhost:8094/report-viewer.html?bucket=arka-reports-exports&key=sales-summary%2FAmerica-Lima%2F2026-04-23_to_2026-04-23.json")
        String viewerUrl,
        @Schema(example = "2026-04-23T16:15:12.015276600Z")
        Instant exportedAt
) {

    public static SalesSummaryExportResponse fromDomain(SalesSummaryExportResult result) {
        return new SalesSummaryExportResponse(
                result.bucketName(),
                result.objectKey(),
                result.location(),
                result.downloadUrl(),
                result.viewerUrl(),
                result.exportedAt()
        );
    }
}
