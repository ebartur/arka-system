package pe.com.arka.orders.usecase.order;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.orders.model.order.Order;
import pe.com.arka.orders.model.order.OrderItem;
import pe.com.arka.orders.model.order.OrderStatus;
import pe.com.arka.orders.model.order.exceptions.OrderNotFoundException;
import pe.com.arka.orders.model.order.gateways.OrderGateway;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetOrderDetailUseCaseTest {

    @InjectMocks
    private GetOrderDetailUseCase useCase;

    @Mock
    private OrderGateway orderGateway;

    @Test
    void shouldReturnOrderWhenGatewayFindsIt() {
        Order order = buildOrder();
        when(orderGateway.findOrderByIdAndCustomerEmail("order-1", "warehouse1@arka.com"))
                .thenReturn(Mono.just(order));

        StepVerifier.create(useCase.execute("order-1", "warehouse1@arka.com"))
                .expectNext(order)
                .verifyComplete();

        verify(orderGateway).findOrderByIdAndCustomerEmail("order-1", "warehouse1@arka.com");
    }

    @Test
    void shouldFailWhenOrderDoesNotBelongToCustomer() {
        when(orderGateway.findOrderByIdAndCustomerEmail("order-1", "warehouse1@arka.com"))
                .thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute("order-1", "warehouse1@arka.com"))
                .expectErrorSatisfies(error -> assertThat(error).isInstanceOf(OrderNotFoundException.class))
                .verify();
    }

    private Order buildOrder() {
        return new Order(
                "order-1",
                "cust-1",
                "warehouse1@arka.com",
                "CART-1001",
                OrderStatus.CONFIRMED,
                new BigDecimal("378000.00"),
                List.of(new OrderItem(
                        "item-1",
                        "order-1",
                        "prod-1",
                        "KB-MECH-001",
                        "Teclado Mecanico RGB",
                        2,
                        new BigDecimal("189000.00"),
                        new BigDecimal("378000.00")
                )),
                Instant.parse("2026-04-04T16:00:00Z"),
                Instant.parse("2026-04-04T16:00:00Z")
        );
    }
}
