package pe.com.arka.inventory.usecase.inventory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.inventory.model.inventory.Product;
import pe.com.arka.inventory.model.inventory.gateways.InventoryGateway;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetProductByIdUseCaseTest {

    @InjectMocks
    private GetProductByIdUseCase useCase;

    @Mock
    private InventoryGateway inventoryGateway;

    @Test
    void shouldDelegateToGateway() {
        Product product = new Product(
                "prod-1",
                "SKU-1",
                "Mouse",
                new BigDecimal("99.90"),
                12,
                10,
                false,
                Instant.parse("2026-04-10T04:02:55Z"),
                Instant.parse("2026-04-10T04:02:55Z")
        );
        when(inventoryGateway.getProductById("prod-1")).thenReturn(Mono.just(product));

        StepVerifier.create(useCase.execute("prod-1"))
                .expectNext(product)
                .verifyComplete();

        verify(inventoryGateway).getProductById("prod-1");
    }
}
