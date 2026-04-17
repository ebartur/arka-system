package pe.com.arka.orders.usecase.order;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.orders.model.order.OrderHistoryPage;
import pe.com.arka.orders.model.order.exceptions.InvalidOrderException;
import pe.com.arka.orders.model.order.gateways.OrderGateway;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetOrderHistoryUseCaseTest {

    @InjectMocks
    private GetOrderHistoryUseCase useCase;

    @Mock
    private OrderGateway orderGateway;

    @Test
    void shouldDelegateHistoryQueryToGateway() {
        OrderHistoryPage historyPage = new OrderHistoryPage(0, 10, 0, 0, List.of());
        when(orderGateway.findOrdersByCustomerEmail("warehouse1@arka.com", 0, 10))
                .thenReturn(Mono.just(historyPage));

        StepVerifier.create(useCase.execute("warehouse1@arka.com", 0, 10))
                .expectNext(historyPage)
                .verifyComplete();

        verify(orderGateway).findOrdersByCustomerEmail("warehouse1@arka.com", 0, 10);
    }

    @Test
    void shouldRejectInvalidPagination() {
        assertThatThrownBy(() -> useCase.execute("warehouse1@arka.com", -1, 10))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessage("La pagina debe ser mayor o igual que cero");
    }
}
