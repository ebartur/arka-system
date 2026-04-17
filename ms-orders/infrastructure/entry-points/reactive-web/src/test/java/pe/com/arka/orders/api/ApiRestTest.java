package pe.com.arka.orders.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import pe.com.arka.orders.model.order.Order;
import pe.com.arka.orders.model.order.OrderHistoryPage;
import pe.com.arka.orders.model.order.OrderItem;
import pe.com.arka.orders.model.order.OrderStatus;
import pe.com.arka.orders.model.order.exceptions.InvalidOrderException;
import pe.com.arka.orders.usecase.order.CreateOrderUseCase;
import pe.com.arka.orders.usecase.order.GetOrderDetailUseCase;
import pe.com.arka.orders.usecase.order.GetOrderHistoryUseCase;
import pe.com.arka.orders.usecase.order.HandleStockRejectedUseCase;
import pe.com.arka.orders.usecase.order.HandleStockReservedUseCase;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class ApiRestTest {

    private WebTestClient webTestClient;
    private CreateOrderUseCase createOrderUseCase;
    private GetOrderHistoryUseCase getOrderHistoryUseCase;
    private GetOrderDetailUseCase getOrderDetailUseCase;
    private HandleStockReservedUseCase handleStockReservedUseCase;
    private HandleStockRejectedUseCase handleStockRejectedUseCase;

    @BeforeEach
    void setUp() {
        createOrderUseCase = Mockito.mock(CreateOrderUseCase.class);
        getOrderHistoryUseCase = Mockito.mock(GetOrderHistoryUseCase.class);
        getOrderDetailUseCase = Mockito.mock(GetOrderDetailUseCase.class);
        handleStockReservedUseCase = Mockito.mock(HandleStockReservedUseCase.class);
        handleStockRejectedUseCase = Mockito.mock(HandleStockRejectedUseCase.class);
        webTestClient = WebTestClient.bindToController(new ApiRest(
                        createOrderUseCase,
                        getOrderHistoryUseCase,
                        getOrderDetailUseCase,
                        handleStockReservedUseCase,
                        handleStockRejectedUseCase
                ))
                .controllerAdvice(new GlobalExceptionHandler())
                .configureClient()
                .build();
    }

    @Test
    void shouldCreateOrder() {
        when(createOrderUseCase.execute(any())).thenReturn(Mono.just(buildOrder(OrderStatus.PENDING)));

        webTestClient.post()
                .uri("/api/v1/orders")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                          "customerId": "cust-1",
                          "customerEmail": "warehouse1@arka.com",
                          "reference": "CART-1001",
                          "items": [
                            {
                              "productId": "prod-1",
                              "sku": "KB-MECH-001",
                              "productName": "Teclado Mecanico RGB",
                              "quantity": 2,
                              "unitPrice": 189000.00
                            }
                          ]
                        }
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.orderId").isEqualTo("order-1")
                .jsonPath("$.status").isEqualTo("PENDING")
                .jsonPath("$.reference").isEqualTo("CART-1001")
                .jsonPath("$.items[0].productId").isEqualTo("prod-1")
                .jsonPath("$.items[0].quantity").isEqualTo(2);
    }

    @Test
    void shouldConfirmOrderFromInternalSagaEndpoint() {
        when(handleStockReservedUseCase.execute("order-1")).thenReturn(Mono.just(buildOrder(OrderStatus.CONFIRMED)));

        webTestClient.post()
                .uri("/api/v1/orders/internal/order-1/stock-reserved")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.orderId").isEqualTo("order-1")
                .jsonPath("$.status").isEqualTo("CONFIRMED");
    }

    @Test
    void shouldCancelOrderFromInternalSagaEndpoint() {
        when(handleStockRejectedUseCase.execute(eq("order-1"), eq("INSUFFICIENT_STOCK")))
                .thenReturn(Mono.just(buildOrder(OrderStatus.CANCELLED)));

        webTestClient.post()
                .uri("/api/v1/orders/internal/order-1/stock-rejected")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                          "reason": "INSUFFICIENT_STOCK"
                        }
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.orderId").isEqualTo("order-1")
                .jsonPath("$.status").isEqualTo("CANCELLED");
    }

    @Test
    void shouldReturnOrderHistoryForAuthenticatedCustomer() {
        when(getOrderHistoryUseCase.execute("warehouse1@arka.com", 0, 10))
                .thenReturn(Mono.just(new OrderHistoryPage(
                        0,
                        10,
                        1,
                        1,
                        List.of(buildOrder(OrderStatus.CONFIRMED))
                )));

        webTestClient.get()
                .uri("/api/v1/orders/me?page=0&size=10")
                .header("X-User-Email", "warehouse1@arka.com")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.currentPage").isEqualTo(0)
                .jsonPath("$.pageSize").isEqualTo(10)
                .jsonPath("$.totalItems").isEqualTo(1)
                .jsonPath("$.orders[0].orderId").isEqualTo("order-1")
                .jsonPath("$.orders[0].status").isEqualTo("CONFIRMED");
    }

    @Test
    void shouldReturnOrderDetailForAuthenticatedCustomer() {
        when(getOrderDetailUseCase.execute("order-1", "warehouse1@arka.com"))
                .thenReturn(Mono.just(buildOrder(OrderStatus.CONFIRMED)));

        webTestClient.get()
                .uri("/api/v1/orders/me/order-1")
                .header("X-User-Email", "warehouse1@arka.com")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.orderId").isEqualTo("order-1")
                .jsonPath("$.customerEmail").isEqualTo("warehouse1@arka.com")
                .jsonPath("$.items[0].sku").isEqualTo("KB-MECH-001");
    }

    @Test
    void shouldReturnBadRequestWhenOrderIsInvalid() {
        when(createOrderUseCase.execute(any())).thenReturn(Mono.error(new InvalidOrderException("La orden debe incluir al menos un item")));

        webTestClient.post()
                .uri("/api/v1/orders")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                          "customerId": "cust-1",
                          "customerEmail": "warehouse1@arka.com",
                          "reference": "CART-1001",
                          "items": []
                        }
                        """)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("INVALID_ORDER");
    }

    private Order buildOrder(OrderStatus status) {
        return new Order(
                "order-1",
                "cust-1",
                "warehouse1@arka.com",
                "CART-1001",
                status,
                new BigDecimal("378000.00"),
                List.of(new OrderItem(
                        "item-1",
                        "order-1",
                        "prod-1",
                        "KB-MECH-001",
                        "Teclado Mecanico RGB",
                        2,
                        new BigDecimal("189000.00"),
                        new BigDecimal("378000.00")
                )),
                Instant.parse("2026-04-04T16:00:00Z"),
                Instant.parse("2026-04-04T16:00:00Z")
        );
    }
}
