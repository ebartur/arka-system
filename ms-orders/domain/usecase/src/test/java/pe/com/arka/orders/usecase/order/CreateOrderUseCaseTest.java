package pe.com.arka.orders.usecase.order;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.orders.model.order.CreateOrderCommand;
import pe.com.arka.orders.model.order.CreateOrderItemCommand;
import pe.com.arka.orders.model.order.Order;
import pe.com.arka.orders.model.order.OrderItem;
import pe.com.arka.orders.model.order.OrderStatus;
import pe.com.arka.orders.model.order.exceptions.InvalidOrderException;
import pe.com.arka.orders.model.order.gateways.OrderGateway;
import pe.com.arka.orders.model.payment.PaymentResult;
import pe.com.arka.orders.model.payment.PaymentStatus;
import pe.com.arka.orders.model.payment.gateways.PaymentGateway;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateOrderUseCaseTest {

    @InjectMocks
    private CreateOrderUseCase useCase;

    @Mock
    private OrderGateway orderGateway;

    @Mock
    private PaymentGateway paymentGateway;

    @Test
    void shouldDelegateToGatewayWhenCommandIsValid() {
        CreateOrderCommand command = new CreateOrderCommand(
                "cust-1",
                "warehouse1@arka.com",
                "REF-1001",
                "CARD",
                "tok_visa",
                List.of(new CreateOrderItemCommand("prod-1", "KB-MECH-001", "Teclado Mecanico RGB", 2, new BigDecimal("189000.00")))
        );
        Order order = new Order(
                "order-1",
                "cust-1",
                "warehouse1@arka.com",
                "REF-1001",
                OrderStatus.PENDING,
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

        when(paymentGateway.charge(any())).thenReturn(Mono.just(
                new PaymentResult("pay-1", "REF-1001", PaymentStatus.APPROVED, "SIMULATED_PAYMENT_APPROVED")
        ));
        when(orderGateway.createOrder(command)).thenReturn(Mono.just(order));

        StepVerifier.create(useCase.execute(command))
                .expectNext(order)
                .verifyComplete();

        verify(paymentGateway).charge(any());
        verify(orderGateway).createOrder(command);
    }

    @Test
    void shouldRejectCommandWithoutItems() {
        assertThatThrownBy(() -> useCase.execute(new CreateOrderCommand(
                "cust-1",
                "warehouse1@arka.com",
                "REF-1001",
                "CARD",
                "tok_visa",
                List.of()
        )))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessage("La orden debe incluir al menos un item");
    }
}
