package pe.com.arka.reports.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.com.arka.reports.api.dto.ApiErrorResponse;
import pe.com.arka.reports.api.dto.SalesOrderResponse;
import pe.com.arka.reports.api.dto.SalesSummaryExportResponse;
import pe.com.arka.reports.api.dto.SalesSummaryResponse;
import pe.com.arka.reports.model.report.SalesOrderStatus;
import pe.com.arka.reports.model.report.exceptions.InvalidReportException;
import pe.com.arka.reports.usecase.report.ExportSalesSummaryUseCase;
import pe.com.arka.reports.usecase.report.GetSalesSummaryExportContentUseCase;
import pe.com.arka.reports.usecase.report.GetSalesSummaryUseCase;
import pe.com.arka.reports.usecase.report.ListSalesOrdersUseCase;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Locale;

@RestController
@Tag(name = "Reports", description = "Resumen comercial, ordenes proyectadas y exportacion cloud-ready")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping(value = "/api/v1/reports", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
public class ApiRest {

    private final ExportSalesSummaryUseCase exportSalesSummaryUseCase;
    private final GetSalesSummaryExportContentUseCase getSalesSummaryExportContentUseCase;
    private final GetSalesSummaryUseCase getSalesSummaryUseCase;
    private final ListSalesOrdersUseCase listSalesOrdersUseCase;
    private final String defaultZone;

    public ApiRest(
            ExportSalesSummaryUseCase exportSalesSummaryUseCase,
            GetSalesSummaryExportContentUseCase getSalesSummaryExportContentUseCase,
            GetSalesSummaryUseCase getSalesSummaryUseCase,
            ListSalesOrdersUseCase listSalesOrdersUseCase,
            @Value("${reports.default-zone:UTC}") String defaultZone
    ) {
        this.exportSalesSummaryUseCase = exportSalesSummaryUseCase;
        this.getSalesSummaryExportContentUseCase = getSalesSummaryExportContentUseCase;
        this.getSalesSummaryUseCase = getSalesSummaryUseCase;
        this.listSalesOrdersUseCase = listSalesOrdersUseCase;
        this.defaultZone = defaultZone;
    }

    @Operation(summary = "Obtener resumen de ventas", description = "Calcula metricas comerciales desde la proyeccion de reporting.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resumen calculado",
                    content = @Content(schema = @Schema(implementation = SalesSummaryResponse.class))),
            @ApiResponse(responseCode = "400", description = "Parametros invalidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping(path = "/sales/summary")
    @ResponseStatus(HttpStatus.OK)
    public Mono<SalesSummaryResponse> getSalesSummary(
            @Parameter(description = "Fecha inicial en formato YYYY-MM-DD", example = "2026-04-23")
            @RequestParam("from") String from,
            @Parameter(description = "Fecha final en formato YYYY-MM-DD", example = "2026-04-23")
            @RequestParam("to") String to,
            @Parameter(description = "Zona horaria IANA", example = "America/Lima")
            @RequestParam(name = "zone", required = false) String zone
    ) {
        LocalDate fromDate = parseDate("from", from);
        LocalDate toDate = parseDate("to", to);
        ZoneId zoneId = resolveZone(zone);

        return getSalesSummaryUseCase.execute(fromDate, toDate, zoneId)
                .map(summary -> SalesSummaryResponse.fromDomain(summary, zoneId));
    }

    @Operation(summary = "Exportar resumen de ventas", description = "Genera el resumen y lo exporta a almacenamiento tipo S3.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reporte exportado",
                    content = @Content(schema = @Schema(implementation = SalesSummaryExportResponse.class))),
            @ApiResponse(responseCode = "400", description = "Parametros invalidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(path = "/sales/summary/export")
    @ResponseStatus(HttpStatus.OK)
    public Mono<SalesSummaryExportResponse> exportSalesSummary(
            @Parameter(description = "Fecha inicial en formato YYYY-MM-DD", example = "2026-04-23")
            @RequestParam("from") String from,
            @Parameter(description = "Fecha final en formato YYYY-MM-DD", example = "2026-04-23")
            @RequestParam("to") String to,
            @Parameter(description = "Zona horaria IANA", example = "America/Lima")
            @RequestParam(name = "zone", required = false) String zone
    ) {
        LocalDate fromDate = parseDate("from", from);
        LocalDate toDate = parseDate("to", to);
        ZoneId zoneId = resolveZone(zone);

        return exportSalesSummaryUseCase.execute(fromDate, toDate, zoneId)
                .map(SalesSummaryExportResponse::fromDomain);
    }

    @Operation(summary = "Leer contenido exportado", description = "Recupera el JSON exportado desde el bucket y key indicados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contenido JSON exportado"),
            @ApiResponse(responseCode = "400", description = "Parametros invalidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping(path = "/sales/summary/export/content", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public Mono<ResponseEntity<String>> getExportedSalesSummaryContent(
            @Parameter(description = "Nombre del bucket", example = "arka-reports-exports")
            @RequestParam("bucket") String bucketName,
            @Parameter(description = "Clave del objeto exportado", example = "sales-summary/America-Lima/2026-04-23_to_2026-04-23.json")
            @RequestParam("key") String objectKey
    ) {
        return getSalesSummaryExportContentUseCase.execute(bucketName, objectKey)
                .map(content -> ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(content));
    }

    @Operation(summary = "Listar ordenes de venta", description = "Lista la proyeccion de ordenes consumida por reports desde eventos de orders.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ordenes proyectadas",
                    content = @Content(schema = @Schema(implementation = SalesOrderResponse.class))),
            @ApiResponse(responseCode = "400", description = "Parametros invalidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping(path = "/sales/orders")
    @ResponseStatus(HttpStatus.OK)
    public Flux<SalesOrderResponse> listSalesOrders(
            @Parameter(description = "Fecha inicial en formato YYYY-MM-DD", example = "2026-04-23")
            @RequestParam("from") String from,
            @Parameter(description = "Fecha final en formato YYYY-MM-DD", example = "2026-04-23")
            @RequestParam("to") String to,
            @Parameter(description = "Filtro opcional por estado", example = "CONFIRMED")
            @RequestParam(name = "status", required = false) String status,
            @Parameter(description = "Zona horaria IANA", example = "America/Lima")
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
