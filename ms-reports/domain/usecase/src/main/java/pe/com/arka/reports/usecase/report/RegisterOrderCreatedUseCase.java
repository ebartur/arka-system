package pe.com.arka.reports.usecase.report;

import pe.com.arka.reports.model.report.SalesOrderProjection;
import pe.com.arka.reports.model.report.events.OrderCreatedReportEvent;
import pe.com.arka.reports.model.report.exceptions.InvalidReportException;
import pe.com.arka.reports.model.report.gateways.ReportsRepository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public class RegisterOrderCreatedUseCase {

    private final ReportsRepository reportsRepository;

    public RegisterOrderCreatedUseCase(ReportsRepository reportsRepository) {
        this.reportsRepository = reportsRepository;
    }

    public Mono<SalesOrderProjection> execute(OrderCreatedReportEvent event) {
        validate(event);
        return reportsRepository.upsertOrderCreated(event);
    }

    private void validate(OrderCreatedReportEvent event) {
        if (event == null) {
            throw new InvalidReportException("El evento order-created es obligatorio");
        }
        if (isBlank(event.orderId())) {
            throw new InvalidReportException("El orderId es obligatorio");
        }
        if (isBlank(event.customerEmail())) {
            throw new InvalidReportException("El customerEmail es obligatorio");
        }
        if (isBlank(event.reference())) {
            throw new InvalidReportException("La referencia es obligatoria");
        }
        if (event.totalAmount() == null || event.totalAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidReportException("El totalAmount debe ser mayor o igual que cero");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
