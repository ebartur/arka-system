package pe.com.arka.orders.api.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.CorsWebFilter;
import pe.com.arka.orders.api.ApiRest;
import pe.com.arka.orders.api.GlobalExceptionHandler;
import pe.com.arka.orders.model.order.Order;
import pe.com.arka.orders.model.order.OrderItem;
import pe.com.arka.orders.model.order.OrderStatus;
import pe.com.arka.orders.usecase.order.CreateOrderUseCase;
import pe.com.arka.orders.usecase.order.GetOrderDetailUseCase;
import pe.com.arka.orders.usecase.order.GetOrderHistoryUseCase;
import pe.com.arka.orders.usecase.order.HandleStockRejectedUseCase;
import pe.com.arka.orders.usecase.order.HandleStockReservedUseCase;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ConfigTest {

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
                .webFilter(new CorsConfig().corsWebFilter(List.of("http://localhost:4200")))
                .webFilter(new SecurityHeadersConfig())
                .configureClient()
                .build();
    }

    @Test
    void shouldExposeSecurityHeadersOnSuccessfulPost() {
        when(createOrderUseCase.execute(any())).thenReturn(Mono.just(buildOrder(OrderStatus.PENDING)));

        webTestClient.post()
                .uri("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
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
                .expectHeader().valueEquals("Content-Security-Policy",
                        "default-src 'self'; frame-ancestors 'self'; form-action 'self'")
                .expectHeader().valueEquals("Strict-Transport-Security", "max-age=31536000; includeSubDomains; preload")
                .expectHeader().valueEquals("X-Content-Type-Options", "nosniff")
                .expectHeader().valueEquals("Server", "")
                .expectHeader().valueEquals("Cache-Control", "no-store")
                .expectHeader().valueEquals("Pragma", "no-cache")
                .expectHeader().valueEquals("Referrer-Policy", "strict-origin-when-cross-origin");
    }

    @Test
    void corsConfigurationShouldAllowConfiguredOriginAndPostMethod() {
        CorsWebFilter corsWebFilter = new CorsConfig().corsWebFilter(List.of("http://localhost:4200"));
        CorsConfigurationSource configurationSource =
                (CorsConfigurationSource) ReflectionTestUtils.getField(corsWebFilter, "configSource");

        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.options("/api/v1/orders").build()
        );

        CorsConfiguration configuration = configurationSource.getCorsConfiguration(exchange);

        assertThat(configuration).isNotNull();
        assertThat(configuration.getAllowedOrigins()).contains("http://localhost:4200");
        assertThat(configuration.getAllowedMethods()).contains("POST", "GET", "OPTIONS");
        assertThat(configuration.getAllowedHeaders()).contains("*");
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
