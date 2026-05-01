package pe.com.arka.orders.events;

import io.cloudevents.CloudEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.api.domain.DomainEventBus;
import pe.com.arka.orders.model.order.OrderStatus;
import pe.com.arka.orders.model.order.events.OrderCreatedEvent;
import pe.com.arka.orders.model.order.events.OrderCreatedItemEvent;
import pe.com.arka.orders.model.order.events.OrderStatusChangedEvent;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReactiveEventsGatewayTest {

    @Mock
    private DomainEventBus domainEventBus;

    @Mock
    private ObjectMapper objectMapper;

    private ReactiveEventsGateway gateway;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        gateway = new ReactiveEventsGateway(domainEventBus, objectMapper);
        when(domainEventBus.emit(any(CloudEvent.class))).thenReturn(Mono.empty());
    }

    @Test
    void shouldEmitOrderCreatedEventWithExpectedType() {
        OrderCreatedEvent event = new OrderCreatedEvent(
                "order-1",
                "cust-1",
                "warehouse1@arka.com",
                "CART-1001",
                new BigDecimal("378000.00"),
                List.of(new OrderCreatedItemEvent(
                        "prod-1",
                        "KB-MECH-001",
                        "Teclado Mecanico RGB",
                        2,
                        new BigDecimal("189000.00"),
                        new BigDecimal("378000.00")
                )),
                Instant.parse("2026-04-04T19:20:00Z")
        );
        when(objectMapper.valueToTree(event)).thenReturn(mock(ObjectNode.class));

        gateway.emit(event).block();

        ArgumentCaptor<CloudEvent> eventCaptor = ArgumentCaptor.forClass(CloudEvent.class);
        verify(domainEventBus, times(1)).emit(eventCaptor.capture());

        CloudEvent cloudEvent = eventCaptor.getValue();
        assertEquals(ReactiveEventsGateway.ORDER_CREATED_EVENT, cloudEvent.getType());
        assertEquals(ReactiveEventsGateway.EVENT_SOURCE, cloudEvent.getSource().toString());
    }

    @Test
    void shouldEmitOrderStatusChangedEventWithExpectedType() {
        OrderStatusChangedEvent event = new OrderStatusChangedEvent(
                "order-1",
                "cust-1",
                "warehouse1@arka.com",
                "CART-1001",
                new BigDecimal("378000.00"),
                OrderStatus.CONFIRMED,
                "STOCK_RESERVED",
                Instant.parse("2026-04-04T19:21:00Z")
        );
        when(objectMapper.valueToTree(event)).thenReturn(mock(ObjectNode.class));

        gateway.emit(event).block();

        ArgumentCaptor<CloudEvent> eventCaptor = ArgumentCaptor.forClass(CloudEvent.class);
        verify(domainEventBus, times(1)).emit(eventCaptor.capture());

        CloudEvent cloudEvent = eventCaptor.getValue();
        assertEquals(ReactiveEventsGateway.ORDER_STATUS_CHANGED_EVENT, cloudEvent.getType());
    }
}
