package pe.com.arka.inventory.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pe.com.arka.inventory.model.inventory.Product;
import pe.com.arka.inventory.model.inventory.StockAdjustmentResult;
import pe.com.arka.inventory.model.inventory.StockMovementType;
import pe.com.arka.inventory.model.inventory.exceptions.InsufficientStockException;
import pe.com.arka.inventory.model.inventory.exceptions.ProductNotFoundException;
import pe.com.arka.inventory.usecase.inventory.AdjustProductStockUseCase;
import pe.com.arka.inventory.usecase.inventory.GetProductByIdUseCase;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ApiRestTest {

    private WebTestClient webTestClient;

    private AdjustProductStockUseCase useCase;
    private GetProductByIdUseCase getProductByIdUseCase;

    @BeforeEach
    void setUp() {
        useCase = Mockito.mock(AdjustProductStockUseCase.class);
        getProductByIdUseCase = Mockito.mock(GetProductByIdUseCase.class);
        webTestClient = WebTestClient.bindToController(new ApiRest(useCase, getProductByIdUseCase))
                .controllerAdvice(new GlobalExceptionHandler())
                .configureClient()
                .build();
    }

    @Test
    void shouldGetProductById() {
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
                .expectBody()
                .jsonPath("$.id").isEqualTo("prod-1")
                .jsonPath("$.sku").isEqualTo("SKU-1")
                .jsonPath("$.name").isEqualTo("Mouse")
                .jsonPath("$.price").isEqualTo(99.90)
                .jsonPath("$.stock").isEqualTo(12)
                .jsonPath("$.minimumThreshold").isEqualTo(10);
    }

    @Test
    void shouldAdjustStock() {
        when(useCase.execute(any())).thenReturn(Mono.just(new StockAdjustmentResult(
                "prod-1",
                "SKU-1",
                "Mouse",
                12,
                10,
                10,
                true,
                true,
                -2,
                "order-reserved",
                "ORD-1",
                StockMovementType.DECREASE,
                Instant.parse("2026-04-02T12:00:00Z")
        )));

        webTestClient.patch()
                .uri("/api/v1/inventory/products/prod-1/stock")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                          "delta": -2,
                          "reason": "order-reserved",
                          "reference": "ORD-1"
                        }
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.productId").isEqualTo("prod-1")
                .jsonPath("$.currentStock").isEqualTo(10)
                .jsonPath("$.minimumThreshold").isEqualTo(10)
                .jsonPath("$.lowStock").isEqualTo(true)
                .jsonPath("$.lowStockAlertTriggered").isEqualTo(true)
                .jsonPath("$.movementType").isEqualTo("DECREASE");
    }

    @Test
    void shouldReturnConflictWhenStockIsInsufficient() {
        when(useCase.execute(any())).thenReturn(Mono.error(new InsufficientStockException("prod-1", -50)));

        webTestClient.patch()
                .uri("/api/v1/inventory/products/prod-1/stock")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                          "delta": -50,
                          "reason": "order-reserved",
                          "reference": "ORD-1"
                        }
                        """)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.code").isEqualTo("INSUFFICIENT_STOCK")
                .jsonPath("$.path").isEqualTo("/api/v1/inventory/products/prod-1/stock");
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() {
        when(getProductByIdUseCase.execute("prod-missing"))
                .thenReturn(Mono.error(new ProductNotFoundException("prod-missing")));

        webTestClient.get()
                .uri("/api/v1/inventory/products/prod-missing")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.code").isEqualTo("PRODUCT_NOT_FOUND")
                .jsonPath("$.path").isEqualTo("/api/v1/inventory/products/prod-missing");
    }
}
