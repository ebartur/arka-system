package pe.com.arka.orders.api;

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
@RequestMapping(value = "/api/v1/orders", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
@RequiredArgsConstructor
public class ApiRest {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderHistoryUseCase getOrderHistoryUseCase;
    private final GetOrderDetailUseCase getOrderDetailUseCase;
    private final HandleStockReservedUseCase handleStockReservedUseCase;
    private final HandleStockRejectedUseCase handleStockRejectedUseCase;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<CreateOrderResponse> createOrder(
            @RequestHeader(name = "X-User-Email", required = false) String userEmail,
            @RequestBody Mono<CreateOrderRequest> request
    ) {
        return request
                .switchIfEmpty(Mono.error(new InvalidOrderException("El cuerpo de la solicitud es obligatorio")))
                .map(body -> body.toCommand(userEmail))
                .flatMap(createOrderUseCase::execute)
                .map(CreateOrderResponse::fromDomain);
    }

    @GetMapping(path = "/me")
    @ResponseStatus(HttpStatus.OK)
    public Mono<OrderHistoryPageResponse> getMyOrders(
            @RequestHeader(name = "X-User-Email", required = false) String userEmail,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        return getOrderHistoryUseCase.execute(userEmail, page, size)
                .map(OrderHistoryPageResponse::fromDomain);
    }

    @GetMapping(path = "/me/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Mono<CreateOrderResponse> getMyOrderDetail(
            @RequestHeader(name = "X-User-Email", required = false) String userEmail,
            @PathVariable("id") String orderId
    ) {
        return getOrderDetailUseCase.execute(orderId, userEmail)
                .map(CreateOrderResponse::fromDomain);
    }

    @PostMapping(path = "/internal/{id}/stock-reserved")
    @ResponseStatus(HttpStatus.OK)
    public Mono<CreateOrderResponse> handleStockReserved(@PathVariable("id") String orderId) {
        return handleStockReservedUseCase.execute(orderId)
                .map(CreateOrderResponse::fromDomain);
    }

    @PostMapping(path = "/internal/{id}/stock-rejected", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public Mono<CreateOrderResponse> handleStockRejected(
            @PathVariable("id") String orderId,
            @RequestBody Mono<StockRejectedRequest> request
    ) {
        return request
                .defaultIfEmpty(new StockRejectedRequest(null))
                .flatMap(body -> handleStockRejectedUseCase.execute(orderId, body.reason()))
                .map(CreateOrderResponse::fromDomain);
    }
}
