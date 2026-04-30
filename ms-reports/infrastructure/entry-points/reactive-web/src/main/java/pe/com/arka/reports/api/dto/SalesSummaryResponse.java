package pe.com.arka.reports.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.arka.reports.model.report.SalesSummary;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

@Schema(description = "Resumen comercial agregado")
public record SalesSummaryResponse(
        @Schema(example = "2026-04-23")
        LocalDate fromDate,
        @Schema(example = "2026-04-23")
        LocalDate toDate,
        @Schema(example = "America/Lima")
        String zone,
        @Schema(example = "2")
        long totalOrders,
        @Schema(example = "0")
        long pendingOrders,
        @Schema(example = "1")
        long confirmedOrders,
        @Schema(example = "1")
        long cancelledOrders,
        @Schema(example = "950000.00")
        BigDecimal grossRequestedAmount,
        @Schema(example = "950.00")
        BigDecimal confirmedRevenue,
        @Schema(example = "950.00")
        BigDecimal averageConfirmedTicket
) {

    public static SalesSummaryResponse fromDomain(SalesSummary summary, ZoneId zoneId) {
        return new SalesSummaryResponse(
                summary.fromDate(),
                summary.toDate(),
                zoneId.getId(),
                summary.totalOrders(),
                summary.pendingOrders(),
                summary.confirmedOrders(),
                summary.cancelledOrders(),
                summary.grossRequestedAmount(),
                summary.confirmedRevenue(),
                summary.averageConfirmedTicket()
        );
    }
}
