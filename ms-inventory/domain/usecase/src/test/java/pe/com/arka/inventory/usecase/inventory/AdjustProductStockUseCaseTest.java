package pe.com.arka.inventory.usecase.inventory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.inventory.model.inventory.StockAdjustmentCommand;
import pe.com.arka.inventory.model.inventory.StockAdjustmentResult;
import pe.com.arka.inventory.model.inventory.StockMovementType;
import pe.com.arka.inventory.model.inventory.exceptions.InvalidStockAdjustmentException;
import pe.com.arka.inventory.model.inventory.gateways.InventoryGateway;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdjustProductStockUseCaseTest {

    @InjectMocks
    private AdjustProductStockUseCase useCase;

    @Mock
    private InventoryGateway inventoryGateway;

    @Test
    void shouldDelegateToGatewayWhenCommandIsValid() {
        StockAdjustmentCommand command = new StockAdjustmentCommand("prod-1", -3, "order-reserved", "ORD-101");
        StockAdjustmentResult result = new StockAdjustmentResult(
                "prod-1",
                "SKU-1",
                "Keyboard",
                10,
                7,
                10,
                true,
                true,
                -3,
                "order-reserved",
                "ORD-101",
                StockMovementType.DECREASE,
                Instant.parse("2026-04-02T12:00:00Z")
        );
        when(inventoryGateway.adjustStock(command)).thenReturn(Mono.just(result));

        StepVerifier.create(useCase.execute(command))
                .expectNext(result)
                .verifyComplete();

        verify(inventoryGateway).adjustStock(command);
    }

    @Test
    void shouldRejectZeroDelta() {
        assertThatThrownBy(() -> useCase.execute(new StockAdjustmentCommand("prod-1", 0, "manual", null)))
                .isInstanceOf(InvalidStockAdjustmentException.class)
                .hasMessage("El delta no puede ser cero");
    }
}
