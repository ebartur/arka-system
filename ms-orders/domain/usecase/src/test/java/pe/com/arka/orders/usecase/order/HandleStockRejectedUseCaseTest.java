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
class HandleStockRejectedUseCaseTest {

    @InjectMocks
    private HandleStockRejectedUseCase useCase;

    @Mock
    private OrderGateway orderGateway;

    @Mock
    private PaymentGateway paymentGateway;

    @Test
    void shouldDelegateToGatewayWithDefaultReason() {
        Order order = new Order("order-1", "cust-1", "warehouse1@arka.com", "REF-1001", OrderStatus.CANCELLED,
                new BigDecimal("378000.00"), List.of(), Instant.parse("2026-04-04T16:00:00Z"), Instant.parse("2026-04-04T16:05:00Z"));
        when(orderGateway.findOrderById("order-1")).thenReturn(Mono.just(order));
        when(paymentGateway.refund(any())).thenReturn(Mono.just(
                new PaymentResult("pay-1", "REF-1001", PaymentStatus.REFUNDED, "SIMULATED_REFUND_OK")
        ));
        when(orderGateway.handleStockRejected("order-1", "INSUFFICIENT_STOCK")).thenReturn(Mono.just(order));

        StepVerifier.create(useCase.execute("order-1", null))
                .expectNext(order)
                .verifyComplete();

        verify(orderGateway).findOrderById("order-1");
        verify(paymentGateway).refund(any());
        verify(orderGateway).handleStockRejected("order-1", "INSUFFICIENT_STOCK");
    }

    @Test
    void shouldRejectBlankOrderId() {
        assertThatThrownBy(() -> useCase.execute("", "INSUFFICIENT_STOCK"))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessage("El orderId es obligatorio");
    }
}
