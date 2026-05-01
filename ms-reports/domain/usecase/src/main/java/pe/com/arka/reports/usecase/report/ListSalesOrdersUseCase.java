package pe.com.arka.reports.usecase.report;

import pe.com.arka.reports.model.report.SalesOrderProjection;
import pe.com.arka.reports.model.report.SalesOrderStatus;
import pe.com.arka.reports.model.report.exceptions.InvalidReportException;
import pe.com.arka.reports.model.report.gateways.ReportsRepository;
import reactor.core.publisher.Flux;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public class ListSalesOrdersUseCase {

    private final ReportsRepository reportsRepository;

    public ListSalesOrdersUseCase(ReportsRepository reportsRepository) {
        this.reportsRepository = reportsRepository;
    }

    public Flux<SalesOrderProjection> execute(LocalDate fromDate, LocalDate toDate, SalesOrderStatus status, ZoneId zoneId) {
        validate(fromDate, toDate, zoneId);
        Instant fromInstant = fromDate.atStartOfDay(zoneId).toInstant();
        Instant toExclusive = toDate.plusDays(1).atStartOfDay(zoneId).toInstant();

        if (status == null) {
            return reportsRepository.findOrdersCreatedBetween(fromInstant, toExclusive);
        }
        return reportsRepository.findOrdersCreatedBetweenAndStatus(fromInstant, toExclusive, status);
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
