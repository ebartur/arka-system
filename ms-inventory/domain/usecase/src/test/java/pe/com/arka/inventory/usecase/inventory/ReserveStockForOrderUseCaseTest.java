package pe.com.arka.inventory.usecase.inventory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.inventory.model.inventory.OrderStockReservationCommand;
import pe.com.arka.inventory.model.inventory.OrderStockReservationItem;
import pe.com.arka.inventory.model.inventory.OrderStockReservationResult;
import pe.com.arka.inventory.model.inventory.exceptions.InvalidStockAdjustmentException;
import pe.com.arka.inventory.model.inventory.gateways.InventoryGateway;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReserveStockForOrderUseCaseTest {

    @InjectMocks
    private ReserveStockForOrderUseCase useCase;

    @Mock
    private InventoryGateway inventoryGateway;

    @Test
    void shouldDelegateToGatewayWhenCommandIsValid() {
        OrderStockReservationCommand command = new OrderStockReservationCommand(
                "order-1",
                "CART-1001",
                List.of(new OrderStockReservationItem("prod-1", "KB-MECH-001", "Teclado", 2))
        );
        OrderStockReservationResult result = new OrderStockReservationResult(
                "order-1",
                true,
                null,
                Instant.parse("2026-04-04T18:00:00Z")
        );

        when(inventoryGateway.reserveStockForOrder(command)).thenReturn(Mono.just(result));

        StepVerifier.create(useCase.execute(command))
                .expectNext(result)
                .verifyComplete();

        verify(inventoryGateway).reserveStockForOrder(command);
    }

    @Test
    void shouldRejectCommandWithoutItems() {
        assertThatThrownBy(() -> useCase.execute(new OrderStockReservationCommand(
                "order-1",
                "CART-1001",
                List.of()
        )))
                .isInstanceOf(InvalidStockAdjustmentException.class)
                .hasMessage("La orden debe incluir al menos un item");
    }
}
