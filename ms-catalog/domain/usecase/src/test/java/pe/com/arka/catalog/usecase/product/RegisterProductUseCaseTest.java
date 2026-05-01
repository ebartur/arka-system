package pe.com.arka.catalog.usecase.product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.catalog.model.events.ProductRegisteredEvent;
import pe.com.arka.catalog.model.product.Product;
import pe.com.arka.catalog.model.product.gateways.ProductRegistrationGateway;
import pe.com.arka.catalog.model.product.gateways.ProductRepository;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterProductUseCaseTest {

    private RegisterProductUseCase useCase;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductRegistrationGateway productRegistrationGateway;

    @BeforeEach
    void setUp() {
        useCase = new RegisterProductUseCase(productRepository, productRegistrationGateway);
    }

    @Test
    void shouldPersistProductAndQueueOutboxEvent() {
        when(productRepository.existsBySku("SKU-1")).thenReturn(Mono.just(false));
        when(productRegistrationGateway.saveProductAndQueueEvent(any(Product.class), any(ProductRegisteredEvent.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.register(
                        "SKU-1",
                        "Producto Demo",
                        "Descripcion demo",
                        new BigDecimal("95.00"),
                        10
                ))
                .assertNext(product -> {
                    assertThat(product.getSku()).isEqualTo("SKU-1");
                    assertThat(product.getStock()).isEqualTo(10);
                })
                .verifyComplete();

        ArgumentCaptor<ProductRegisteredEvent> eventCaptor = ArgumentCaptor.forClass(ProductRegisteredEvent.class);
        verify(productRegistrationGateway).saveProductAndQueueEvent(any(Product.class), eventCaptor.capture());

        ProductRegisteredEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.sku()).isEqualTo("SKU-1");
        assertThat(capturedEvent.name()).isEqualTo("Producto Demo");
        assertThat(capturedEvent.stock()).isEqualTo(10);
    }
}
