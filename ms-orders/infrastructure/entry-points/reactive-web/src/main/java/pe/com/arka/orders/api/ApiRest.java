package pe.com.arka.orders.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.com.arka.orders.api.dto.ApiErrorResponse;
import pe.com.arka.orders.api.dto.CreateOrderRequest;
import pe.com.arka.orders.api.dto.CreateOrderResponse;
import pe.com.arka.orders.api.dto.OrderHistoryPageResponse;
import pe.com.arka.orders.api.dto.StockRejectedRequest;
import pe.com.arka.orders.model.order.exceptions.InvalidOrderException;
import pe.com.arka.orders.usecase.order.CreateOrderUseCase;
import pe.com.arka.orders.usecase.order.GetOrderDetailUseCase;
import pe.com.arka.orders.usecase.order.GetOrderHistoryUseCase;
import pe.com.arka.orders.usecase.order.HandleStockRejectedUseCase;
import pe.com.arka.orders.usecase.order.HandleStockReservedUseCase;
import reactor.core.publisher.Mono;

@RestController
@Tag(name = "Orders", description = "Checkout, historial y callbacks internos de saga")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping(value = "/api/v1/orders", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
@RequiredArgsConstructor
public class ApiRest {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderHistoryUseCase getOrderHistoryUseCase;
    private final GetOrderDetailUseCase getOrderDetailUseCase;
    private final HandleStockReservedUseCase handleStockReservedUseCase;
    private final HandleStockRejectedUseCase handleStockRejectedUseCase;

    @Operation(
            summary = "Crear orden",
            description = "Valida pago, crea la orden en PENDING y publica el evento inicial de la saga."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Orden creada",
                    content = @Content(schema = @Schema(implementation = CreateOrderResponse.class))),
            @ApiResponse(responseCode = "400", description = "Orden invalida",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno controlado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<CreateOrderResponse> createOrder(
            @Parameter(description = "Email autenticado propagado por gateway", example = "tester@arka.com")
            @RequestHeader(name = "X-User-Email", required = false) String userEmail,
            @RequestBody Mono<CreateOrderRequest> request
    ) {
        return request
                .switchIfEmpty(Mono.error(new InvalidOrderException("El cuerpo de la solicitud es obligatorio")))
                .map(body -> body.toCommand(userEmail))
                .flatMap(createOrderUseCase::execute)
                .map(CreateOrderResponse::fromDomain);
    }

    @Operation(summary = "Listar mis ordenes", description = "Devuelve el historial paginado del usuario autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial obtenido",
                    content = @Content(schema = @Schema(implementation = OrderHistoryPageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Parametros invalidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping(path = "/me")
    @ResponseStatus(HttpStatus.OK)
    public Mono<OrderHistoryPageResponse> getMyOrders(
            @Parameter(description = "Email autenticado propagado por gateway", example = "tester@arka.com")
            @RequestHeader(name = "X-User-Email", required = false) String userEmail,
            @Parameter(description = "Pagina solicitada", example = "0")
            @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Tamano de pagina", example = "10")
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        return getOrderHistoryUseCase.execute(userEmail, page, size)
                .map(OrderHistoryPageResponse::fromDomain);
    }

    @Operation(summary = "Consultar detalle de orden", description = "Obtiene una orden del usuario autenticado por id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orden encontrada",
                    content = @Content(schema = @Schema(implementation = CreateOrderResponse.class))),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping(path = "/me/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Mono<CreateOrderResponse> getMyOrderDetail(
            @Parameter(description = "Email autenticado propagado por gateway", example = "tester@arka.com")
            @RequestHeader(name = "X-User-Email", required = false) String userEmail,
            @Parameter(description = "Identificador de la orden", example = "42e8e88d-0fee-4a2b-85ac-65ff7b009dbb")
            @PathVariable("id") String orderId
    ) {
        return getOrderDetailUseCase.execute(orderId, userEmail)
                .map(CreateOrderResponse::fromDomain);
    }

    @Operation(summary = "Confirmar reserva interna", description = "Callback interno usado por la saga cuando inventory reserva stock.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orden confirmada",
                    content = @Content(schema = @Schema(implementation = CreateOrderResponse.class))),
            @ApiResponse(responseCode = "409", description = "Transicion invalida",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(path = "/internal/{id}/stock-reserved")
    @ResponseStatus(HttpStatus.OK)
    public Mono<CreateOrderResponse> handleStockReserved(
            @Parameter(description = "Identificador de la orden", example = "42e8e88d-0fee-4a2b-85ac-65ff7b009dbb")
            @PathVariable("id") String orderId
    ) {
        return handleStockReservedUseCase.execute(orderId)
                .map(CreateOrderResponse::fromDomain);
    }

    @Operation(summary = "Rechazar reserva interna", description = "Callback interno usado por la saga para disparar compensacion por rechazo de stock.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orden cancelada",
                    content = @Content(schema = @Schema(implementation = CreateOrderResponse.class))),
            @ApiResponse(responseCode = "409", description = "Transicion invalida",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(path = "/internal/{id}/stock-rejected", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public Mono<CreateOrderResponse> handleStockRejected(
            @Parameter(description = "Identificador de la orden", example = "d00168c5-b561-4cb1-8541-cf5a8c53a5d3")
            @PathVariable("id") String orderId,
            @RequestBody Mono<StockRejectedRequest> request
    ) {
        return request
                .defaultIfEmpty(new StockRejectedRequest(null))
                .flatMap(body -> handleStockRejectedUseCase.execute(orderId, body.reason()))
                .map(CreateOrderResponse::fromDomain);
    }
}
