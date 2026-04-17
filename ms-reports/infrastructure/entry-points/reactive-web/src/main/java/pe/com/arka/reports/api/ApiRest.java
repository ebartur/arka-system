package pe.com.arka.reports.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.com.arka.reports.api.dto.SalesOrderResponse;
import pe.com.arka.reports.api.dto.SalesSummaryExportResponse;
import pe.com.arka.reports.api.dto.SalesSummaryResponse;
import pe.com.arka.reports.model.report.SalesOrderStatus;
import pe.com.arka.reports.model.report.exceptions.InvalidReportException;
import pe.com.arka.reports.usecase.report.ExportSalesSummaryUseCase;
import pe.com.arka.reports.usecase.report.GetSalesSummaryUseCase;
import pe.com.arka.reports.usecase.report.ListSalesOrdersUseCase;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Locale;

@RestController
@RequestMapping(value = "/api/v1/reports", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
public class ApiRest {

    private final ExportSalesSummaryUseCase exportSalesSummaryUseCase;
    private final GetSalesSummaryUseCase getSalesSummaryUseCase;
    private final ListSalesOrdersUseCase listSalesOrdersUseCase;
    private final String defaultZone;

    public ApiRest(
            ExportSalesSummaryUseCase exportSalesSummaryUseCase,
            GetSalesSummaryUseCase getSalesSummaryUseCase,
            ListSalesOrdersUseCase listSalesOrdersUseCase,
            @Value("${reports.default-zone:UTC}") String defaultZone
    ) {
        this.exportSalesSummaryUseCase = exportSalesSummaryUseCase;
        this.getSalesSummaryUseCase = getSalesSummaryUseCase;
        this.listSalesOrdersUseCase = listSalesOrdersUseCase;
        this.defaultZone = defaultZone;
    }

    @GetMapping(path = "/sales/summary")
    @ResponseStatus(HttpStatus.OK)
    public Mono<SalesSummaryResponse> getSalesSummary(
            @RequestParam("from") String from,
            @RequestParam("to") String to,
            @RequestParam(name = "zone", required = false) String zone
    ) {
        LocalDate fromDate = parseDate("from", from);
        LocalDate toDate = parseDate("to", to);
        ZoneId zoneId = resolveZone(zone);

        return getSalesSummaryUseCase.execute(fromDate, toDate, zoneId)
                .map(summary -> SalesSummaryResponse.fromDomain(summary, zoneId));
    }

    @PostMapping(path = "/sales/summary/export")
    @ResponseStatus(HttpStatus.OK)
    public Mono<SalesSummaryExportResponse> exportSalesSummary(
            @RequestParam("from") String from,
            @RequestParam("to") String to,
            @RequestParam(name = "zone", required = false) String zone
    ) {
        LocalDate fromDate = parseDate("from", from);
        LocalDate toDate = parseDate("to", to);
        ZoneId zoneId = resolveZone(zone);

        return exportSalesSummaryUseCase.execute(fromDate, toDate, zoneId)
                .map(SalesSummaryExportResponse::fromDomain);
    }

    @GetMapping(path = "/sales/orders")
    @ResponseStatus(HttpStatus.OK)
    public Flux<SalesOrderResponse> listSalesOrders(
            @RequestParam("from") String from,
            @RequestParam("to") String to,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "zone", required = false) String zone
    ) {
        LocalDate fromDate = parseDate("from", from);
        LocalDate toDate = parseDate("to", to);
        ZoneId zoneId = resolveZone(zone);
        SalesOrderStatus salesOrderStatus = parseStatus(status);

        return listSalesOrdersUseCase.execute(fromDate, toDate, salesOrderStatus, zoneId)
                .map(SalesOrderResponse::fromDomain);
    }

    private LocalDate parseDate(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidReportException("El parametro " + field + " es obligatorio");
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            throw new InvalidReportException("El parametro " + field + " debe tener formato YYYY-MM-DD");
        }
    }

    private ZoneId resolveZone(String zone) {
        String zoneValue = zone == null || zone.isBlank() ? defaultZone : zone;
        try {
            return ZoneId.of(zoneValue);
        } catch (Exception exception) {
            throw new InvalidReportException("La zona horaria " + zoneValue + " no es valida");
        }
    }

    private SalesOrderStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return SalesOrderStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new InvalidReportException("El status " + status + " no es valido");
        }
    }
}
