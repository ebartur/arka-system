package pe.com.arka.reports.model.report;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalesSummary(
        LocalDate fromDate,
        LocalDate toDate,
        long totalOrders,
        long pendingOrders,
        long confirmedOrders,
        long cancelledOrders,
        BigDecimal grossRequestedAmount,
        BigDecimal confirmedRevenue,
        BigDecimal averageConfirmedTicket
) {
}
