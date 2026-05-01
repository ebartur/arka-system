package pe.com.arka.orders.usecase.order;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.orders.model.order.Order;
import pe.com.arka.orders.model.order.OrderStatus;
import pe.com.arka.orders.model.order.exceptions.InvalidOrderException;
import pe.com.arka.orders.model.order.gateways.OrderGateway;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HandleStockReservedUseCaseTest {

    @InjectMocks
    private HandleStockReservedUseCase useCase;

    @Mock
    private OrderGateway orderGateway;

    @Test
    void shouldDelegateToGateway() {
        Order order = new Order("order-1", "cust-1", "warehouse1@arka.com", "CART-1001", OrderStatus.CONFIRMED,
                new BigDecimal("378000.00"), List.of(), Instant.parse("2026-04-04T16:00:00Z"), Instant.parse("2026-04-04T16:05:00Z"));
        when(orderGateway.handleStockReserved("order-1")).thenReturn(Mono.just(order));

        StepVerifier.create(useCase.execute("order-1"))
                .expectNext(order)
                .verifyComplete();

        verify(orderGateway).handleStockReserved("order-1");
    }

    @Test
    void shouldRejectBlankOrderId() {
        assertThatThrownBy(() -> useCase.execute(" "))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessage("El orderId es obligatorio");
    }
}