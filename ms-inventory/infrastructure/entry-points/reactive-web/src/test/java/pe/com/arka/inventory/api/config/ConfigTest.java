package pe.com.arka.inventory.api.config;

import org.junit.jupiter.api.BeforeEach;
import pe.com.arka.inventory.api.ApiRest;
import pe.com.arka.inventory.api.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pe.com.arka.inventory.model.inventory.Product;
import pe.com.arka.inventory.model.inventory.StockAdjustmentResult;
import pe.com.arka.inventory.model.inventory.StockMovementType;
import pe.com.arka.inventory.usecase.inventory.AdjustProductStockUseCase;
import pe.com.arka.inventory.usecase.inventory.GetProductByIdUseCase;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.CorsWebFilter;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ConfigTest {

    private WebTestClient webTestClient;

    private AdjustProductStockUseCase useCase;
    private GetProductByIdUseCase getProductByIdUseCase;

    @BeforeEach
    void setUp() {
        useCase = Mockito.mock(AdjustProductStockUseCase.class);
        getProductByIdUseCase = Mockito.mock(GetProductByIdUseCase.class);
        webTestClient = WebTestClient.bindToController(new ApiRest(useCase, getProductByIdUseCase))
                .controllerAdvice(new GlobalExceptionHandler())
                .webFilter(new CorsConfig().corsWebFilter(List.of("http://localhost:4200")))
                .webFilter(new SecurityHeadersConfig())
                .configureClient()
                .build();
    }

    @Test
    void shouldExposeSecurityHeadersOnSuccessfulGet() {
        when(getProductByIdUseCase.execute("prod-1")).thenReturn(Mono.just(new Product(
                "prod-1",
                "SKU-1",
                "Mouse",
                new BigDecimal("99.90"),
                12,
                10,
                false,
                Instant.parse("2026-04-10T04:02:55Z"),
                Instant.parse("2026-04-10T04:02:55Z")
        )));

        webTestClient.get()
                .uri("/api/v1/inventory/products/prod-1")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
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
    void shouldExposeSecurityHeadersOnSuccessfulPatch() {
        when(useCase.execute(any())).thenReturn(Mono.just(new StockAdjustmentResult(
                "prod-1",
                "SKU-1",
                "Mouse",
                7,
                9,
                10,
                true,
                false,
                2,
                "manual-restock",
                "PO-1",
                StockMovementType.INCREASE,
                Instant.parse("2026-04-02T12:00:00Z")
        )));

        webTestClient.patch()
                .uri("/api/v1/inventory/products/prod-1/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                          "delta": 2,
                          "reason": "manual-restock",
                          "reference": "PO-1"
                        }
                        """)
                .exchange()
                .expectStatus().isOk()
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
    void corsConfigurationShouldAllowConfiguredOriginAndPatchMethod() {
        CorsWebFilter corsWebFilter = new CorsConfig().corsWebFilter(List.of("http://localhost:4200"));
        CorsConfigurationSource configurationSource =
                (CorsConfigurationSource) ReflectionTestUtils.getField(corsWebFilter, "configSource");

        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.options("/api/v1/inventory/products/prod-1/stock").build()
        );

        CorsConfiguration configuration = configurationSource.getCorsConfiguration(exchange);

        assertThat(configuration).isNotNull();
        assertThat(configuration.getAllowedOrigins()).contains("http://localhost:4200");
        assertThat(configuration.getAllowedMethods()).contains("GET", "PATCH", "OPTIONS");
        assertThat(configuration.getAllowedHeaders()).contains("*");
    }
}
