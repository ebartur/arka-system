package pe.com.arka.reports.usecase.report;

import pe.com.arka.reports.model.report.SalesOrderProjection;
import pe.com.arka.reports.model.report.events.OrderStatusChangedReportEvent;
import pe.com.arka.reports.model.report.exceptions.InvalidReportException;
import pe.com.arka.reports.model.report.gateways.ReportsRepository;
import reactor.core.publisher.Mono;

public class RegisterOrderStatusChangedUseCase {

    private final ReportsRepository reportsRepository;

    public RegisterOrderStatusChangedUseCase(ReportsRepository reportsRepository) {
        this.reportsRepository = reportsRepository;
    }

    public Mono<SalesOrderProjection> execute(OrderStatusChangedReportEvent event) {
        validate(event);
        return reportsRepository.upsertOrderStatusChanged(event);
    }

    private void validate(OrderStatusChangedReportEvent event) {
        if (event == null) {
            throw new InvalidReportException("El evento status-changed es obligatorio");
        }
        if (isBlank(event.orderId())) {
            throw new InvalidReportException("El orderId es obligatorio");
        }
        if (isBlank(event.status())) {
            throw new InvalidReportException("El status es obligatorio");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
