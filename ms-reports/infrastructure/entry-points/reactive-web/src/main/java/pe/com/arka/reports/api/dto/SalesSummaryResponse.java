package pe.com.arka.reports.api.dto;

import pe.com.arka.reports.model.report.SalesSummary;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

public record SalesSummaryResponse(
        LocalDate fromDate,
        LocalDate toDate,
        String zone,
        long totalOrders,
        long pendingOrders,
        long confirmedOrders,
        long cancelledOrders,
        BigDecimal grossRequestedAmount,
        BigDecimal confirmedRevenue,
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
