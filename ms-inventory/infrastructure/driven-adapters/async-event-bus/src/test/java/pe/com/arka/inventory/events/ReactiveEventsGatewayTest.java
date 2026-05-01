package pe.com.arka.inventory.events;

import io.cloudevents.CloudEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.api.domain.DomainEventBus;
import pe.com.arka.inventory.model.inventory.events.StockRejectedEvent;
import pe.com.arka.inventory.model.inventory.events.StockReservedEvent;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.Instant;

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
    void shouldEmitReservedEventWithSagaType() {
        StockReservedEvent event = new StockReservedEvent("order-1", Instant.parse("2026-04-04T19:00:00Z"));
        when(objectMapper.valueToTree(event)).thenReturn(mock(ObjectNode.class));

        gateway.emit(event).block();

        ArgumentCaptor<CloudEvent> eventCaptor = ArgumentCaptor.forClass(CloudEvent.class);
        verify(domainEventBus, times(1)).emit(eventCaptor.capture());

        CloudEvent cloudEvent = eventCaptor.getValue();
        assertEquals(ReactiveEventsGateway.STOCK_RESERVED_EVENT, cloudEvent.getType());
        assertEquals(ReactiveEventsGateway.EVENT_SOURCE, cloudEvent.getSource().toString());
    }

    @Test
    void shouldEmitRejectedEventWithSagaType() {
        StockRejectedEvent event = new StockRejectedEvent(
                "order-1",
                "INSUFFICIENT_STOCK",
                Instant.parse("2026-04-04T19:01:00Z")
        );
        when(objectMapper.valueToTree(event)).thenReturn(mock(ObjectNode.class));

        gateway.emit(event).block();

        ArgumentCaptor<CloudEvent> eventCaptor = ArgumentCaptor.forClass(CloudEvent.class);
        verify(domainEventBus, times(1)).emit(eventCaptor.capture());

        CloudEvent cloudEvent = eventCaptor.getValue();
        assertEquals(ReactiveEventsGateway.STOCK_REJECTED_EVENT, cloudEvent.getType());
    }
}
