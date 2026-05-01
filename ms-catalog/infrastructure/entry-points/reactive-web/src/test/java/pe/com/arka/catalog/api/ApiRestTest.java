package pe.com.arka.catalog.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import pe.com.arka.catalog.model.product.Product;
import pe.com.arka.catalog.model.product.exceptions.ProductAlreadyExistsException;
import pe.com.arka.catalog.usecase.product.RegisterProductUseCase;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ApiRestTest {

    private WebTestClient webTestClient;
    private RegisterProductUseCase registerProductUseCase;

    @BeforeEach
    void setUp() {
        registerProductUseCase = Mockito.mock(RegisterProductUseCase.class);
        webTestClient = WebTestClient.bindToController(new ApiRest(registerProductUseCase))
                .controllerAdvice(new GlobalExceptionHandler())
                .configureClient()
                .build();
    }

    @Test
    void shouldCreateProduct() {
        when(registerProductUseCase.register(any(), any(), any(), any(), any()))
                .thenReturn(Mono.just(Product.createNew(
                        "prod-1",
                        "SKU-1",
                        "Mouse",
                        "Mouse gamer",
                        new BigDecimal("99.90"),
                        12,
                        Instant.parse("2026-04-10T04:02:55Z")
                )));

        webTestClient.post()
                .uri("/api/v1/catalog/products")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                          "sku": "SKU-1",
                          "name": "Mouse",
                          "description": "Mouse gamer",
                          "price": 99.90,
                          "stock": 12
                        }
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("prod-1")
                .jsonPath("$.sku").isEqualTo("SKU-1")
                .jsonPath("$.name").isEqualTo("Mouse")
                .jsonPath("$.price").isEqualTo(99.90)
                .jsonPath("$.stock").isEqualTo(12);
    }

    @Test
    void shouldReturnConflictWhenProductAlreadyExists() {
        when(registerProductUseCase.register(any(), any(), any(), any(), any()))
                .thenReturn(Mono.error(new ProductAlreadyExistsException("SKU-1")));

        webTestClient.post()
                .uri("/api/v1/catalog/products")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                          "sku": "SKU-1",
                          "name": "Mouse",
                          "description": "Mouse gamer",
                          "price": 99.90,
                          "stock": 12
                        }
                        """)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.code").isEqualTo("PRODUCT_ALREADY_EXISTS")
                .jsonPath("$.path").isEqualTo("/api/v1/catalog/products");
    }

    @Test
    void shouldPing() {
        webTestClient.get()
                .uri("/api/v1/catalog/ping")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .isEqualTo("ms-catalog OK");
    }
}
