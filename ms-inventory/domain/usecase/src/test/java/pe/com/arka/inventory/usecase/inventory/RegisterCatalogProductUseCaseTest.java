package pe.com.arka.inventory.usecase.inventory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.inventory.model.inventory.CatalogProductRegistrationCommand;
import pe.com.arka.inventory.model.inventory.exceptions.InvalidStockAdjustmentException;
import pe.com.arka.inventory.model.inventory.gateways.InventoryGateway;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterCatalogProductUseCaseTest {

    @InjectMocks
    private RegisterCatalogProductUseCase useCase;

    @Mock
    private InventoryGateway inventoryGateway;

    @Test
    void shouldDelegateToGatewayWhenCommandIsValid() {
        CatalogProductRegistrationCommand command = new CatalogProductRegistrationCommand(
                "prod-1",
                "SKU-100",
                "Producto Demo",
                new BigDecimal("99.90"),
                15
        );

        when(inventoryGateway.registerCatalogProduct(command)).thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute(command))
                .verifyComplete();

        verify(inventoryGateway).registerCatalogProduct(command);
    }

    @Test
    void shouldRejectCommandWithoutProductId() {
        assertThatThrownBy(() -> useCase.execute(new CatalogProductRegistrationCommand(
                "",
                "SKU-100",
                "Producto Demo",
                new BigDecimal("99.90"),
                10
        )))
                .isInstanceOf(InvalidStockAdjustmentException.class)
                .hasMessage("El productId es obligatorio");
    }
}
