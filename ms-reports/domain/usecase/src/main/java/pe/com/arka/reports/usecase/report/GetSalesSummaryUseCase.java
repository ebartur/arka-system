package pe.com.arka.reports.usecase.report;

import pe.com.arka.reports.model.report.SalesOrderProjection;
import pe.com.arka.reports.model.report.SalesOrderStatus;
import pe.com.arka.reports.model.report.SalesSummary;
import pe.com.arka.reports.model.report.exceptions.InvalidReportException;
import pe.com.arka.reports.model.report.gateways.ReportsRepository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public class GetSalesSummaryUseCase {

    private final ReportsRepository reportsRepository;

    public GetSalesSummaryUseCase(ReportsRepository reportsRepository) {
        this.reportsRepository = reportsRepository;
    }

    public Mono<SalesSummary> execute(LocalDate fromDate, LocalDate toDate, ZoneId zoneId) {
        validate(fromDate, toDate, zoneId);
        Instant fromInstant = fromDate.atStartOfDay(zoneId).toInstant();
        Instant toExclusive = toDate.plusDays(1).atStartOfDay(zoneId).toInstant();

        return reportsRepository.findOrdersCreatedBetween(fromInstant, toExclusive)
                .collectList()
                .map(orders -> buildSummary(fromDate, toDate, orders));
    }

    private SalesSummary buildSummary(LocalDate fromDate, LocalDate toDate, List<SalesOrderProjection> orders) {
        long totalOrders = orders.size();
        long pendingOrders = orders.stream().filter(order -> order.status() == SalesOrderStatus.PENDING).count();
        long confirmedOrders = orders.stream().filter(order -> order.status() == SalesOrderStatus.CONFIRMED).count();
        long cancelledOrders = orders.stream().filter(order -> order.status() == SalesOrderStatus.CANCELLED).count();

        BigDecimal grossRequestedAmount = orders.stream()
                .map(SalesOrderProjection::totalAmount)
                .reduce(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), BigDecimal::add);

        BigDecimal confirmedRevenue = orders.stream()
                .filter(order -> order.status() == SalesOrderStatus.CONFIRMED)
                .map(SalesOrderProjection::totalAmount)
                .reduce(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), BigDecimal::add);

        BigDecimal averageConfirmedTicket = confirmedOrders == 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : confirmedRevenue.divide(BigDecimal.valueOf(confirmedOrders), 2, RoundingMode.HALF_UP);

        return new SalesSummary(
                fromDate,
                toDate,
                totalOrders,
                pendingOrders,
                confirmedOrders,
                cancelledOrders,
                grossRequestedAmount,
                confirmedRevenue,
                averageConfirmedTicket
        );
    }

    private void validate(LocalDate fromDate, LocalDate toDate, ZoneId zoneId) {
        if (fromDate == null) {
            throw new InvalidReportException("La fecha from es obligatoria");
        }
        if (toDate == null) {
            throw new InvalidReportException("La fecha to es obligatoria");
        }
        if (zoneId == null) {
            throw new InvalidReportException("La zona horaria es obligatoria");
        }
        if (fromDate.isAfter(toDate)) {
            throw new InvalidReportException("La fecha from no puede ser mayor que to");
        }
    }
}
