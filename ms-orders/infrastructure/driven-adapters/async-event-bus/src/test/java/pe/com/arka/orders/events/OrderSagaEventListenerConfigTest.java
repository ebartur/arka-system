package pe.com.arka.orders.events;

import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.async.api.HandlerRegistry;
import org.reactivecommons.async.api.handlers.EventHandler;
import org.reactivecommons.async.api.handlers.registered.RegisteredEventListener;
import pe.com.arka.orders.model.order.Order;
import pe.com.arka.orders.model.order.OrderStatus;
import pe.com.arka.orders.model.order.events.StockRejectedEvent;
import pe.com.arka.orders.model.order.events.StockReservedEvent;
import pe.com.arka.orders.usecase.order.HandleStockRejectedUseCase;
import pe.com.arka.orders.usecase.order.HandleStockReservedUseCase;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderSagaEventListenerConfigTest {

    @Mock
    private HandleStockReservedUseCase handleStockReservedUseCase;

    @Mock
    private HandleStockRejectedUseCase handleStockRejectedUseCase;

    private HandlerRegistry handlerRegistry;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = JsonMapper.builder().findAndAddModules().build();
        handlerRegistry = new OrderSagaEventListenerConfig(handleStockReservedUseCase, handleStockRejectedUseCase, objectMapper)
                .orderSagaHandlerRegistry();
    }

    @Test
    void shouldRegisterReservedAndRejectedEventNames() {
        List<String> eventNames = handlerRegistry.getDomainEventListeners().get("app").stream()
                .map(RegisteredEventListener::path)
                .toList();

        assertThat(eventNames).contains(
                OrderSagaEventListenerConfig.STOCK_RESERVED_EVENT,
                OrderSagaEventListenerConfig.STOCK_RESERVED_LEGACY_EVENT,
                OrderSagaEventListenerConfig.STOCK_REJECTED_EVENT,
                OrderSagaEventListenerConfig.STOCK_REJECTED_LEGACY_EVENT
        );
    }

    @Test
    void shouldDelegateReservedEventToUseCase() throws Exception {
        when(handleStockReservedUseCase.execute("order-1")).thenReturn(Mono.just(buildOrder(OrderStatus.CONFIRMED)));

        RegisteredEventListener<?, ?> listener = handlerRegistry.getDomainEventListeners().get("app").stream()
                .filter(item -> OrderSagaEventListenerConfig.STOCK_RESERVED_EVENT.equals(item.path()))
                .findFirst()
                .orElseThrow();

        @SuppressWarnings("unchecked")
        EventHandler<CloudEvent> handler = (EventHandler<CloudEvent>) listener.handler();

        StepVerifier.create(handler.handle(buildCloudEvent(
                        OrderSagaEventListenerConfig.STOCK_RESERVED_EVENT,
                        new StockReservedEvent("order-1", Instant.parse("2026-04-04T17:30:00Z"))
                )))
                .verifyComplete();

        verify(handleStockReservedUseCase).execute("order-1");
    }

    @Test
    void shouldDelegateRejectedEventToUseCase() throws Exception {
        when(handleStockRejectedUseCase.execute("order-1", "INSUFFICIENT_STOCK"))
                .thenReturn(Mono.just(buildOrder(OrderStatus.CANCELLED)));

        RegisteredEventListener<?, ?> listener = handlerRegistry.getDomainEventListeners().get("app").stream()
                .filter(item -> OrderSagaEventListenerConfig.STOCK_REJECTED_EVENT.equals(item.path()))
                .findFirst()
                .orElseThrow();

        @SuppressWarnings("unchecked")
        EventHandler<CloudEvent> handler = (EventHandler<CloudEvent>) listener.handler();

        StepVerifier.create(handler.handle(buildCloudEvent(
                        OrderSagaEventListenerConfig.STOCK_REJECTED_EVENT,
                        new StockRejectedEvent("order-1", "INSUFFICIENT_STOCK", Instant.parse("2026-04-04T17:31:00Z"))
                )))
                .verifyComplete();

        verify(handleStockRejectedUseCase).execute("order-1", "INSUFFICIENT_STOCK");
    }

    private CloudEvent buildCloudEvent(String type, Object event) throws Exception {
        return CloudEventBuilder.v1()
                .withId("evt-1")
                .withSource(URI.create("https://arka.com/test"))
                .withType(type)
                .withData("application/json", objectMapper.writeValueAsBytes(event))
                .build();
    }

    private Order buildOrder(OrderStatus status) {
        return new Order(
                "order-1",
                "cust-1",
                "warehouse1@arka.com",
                "CART-1001",
                status,
                new BigDecimal("473000.00"),
                List.of(),
                Instant.parse("2026-04-04T16:00:00Z"),
                Instant.parse("2026-04-04T16:05:00Z")
        );
    }
}