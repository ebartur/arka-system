package pe.com.arka.catalog.api.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import pe.com.arka.catalog.api.ApiRest;
import pe.com.arka.catalog.api.GlobalExceptionHandler;
import pe.com.arka.catalog.usecase.product.RegisterProductUseCase;

import java.util.List;

class ConfigTest {

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        RegisterProductUseCase registerProductUseCase = Mockito.mock(RegisterProductUseCase.class);
        webTestClient = WebTestClient.bindToController(new ApiRest(registerProductUseCase))
                .controllerAdvice(new GlobalExceptionHandler())
                .webFilter(new CorsConfig().corsWebFilter(List.of("http://localhost:4200")))
                .webFilter(new SecurityHeadersConfig())
                .configureClient()
                .build();
    }

    @Test
    void shouldExposeSecurityHeadersOnPing() {
        webTestClient.get()
                .uri("/api/v1/catalog/ping")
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
}
