package pe.com.arka.catalog.events;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pe.com.arka.catalog.model.events.ProductRegisteredEvent;
import reactor.core.publisher.Mono;
import org.reactivecommons.api.domain.DomainEventBus;

import java.math.BigDecimal;

import io.cloudevents.CloudEvent;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
        gateway.topicName = "catalog.product-registered.v1";
        when(domainEventBus.emit(any(CloudEvent.class))).thenReturn(Mono.empty());
    }

    @Test
    void testEmitLogsEvent() {
        ProductRegisteredEvent event = new ProductRegisteredEvent(
                "product-1", "sku-1", "Test product", BigDecimal.TEN, 5);

        when(objectMapper.valueToTree(event)).thenReturn(mock(ObjectNode.class));

        gateway.emit(event).block();

        verify(domainEventBus, times(1)).emit(any(CloudEvent.class));
    }

   @Test
    void testEmitConstructsCloudEvent() {
        ProductRegisteredEvent event = new ProductRegisteredEvent(
                "product-1", "sku-1", "Test product", BigDecimal.TEN, 5);

        when(objectMapper.valueToTree(event)).thenReturn(mock(ObjectNode.class));

        gateway.emit(event).block();

        ArgumentCaptor<CloudEvent> eventCaptor = ArgumentCaptor.forClass(CloudEvent.class);
        verify(domainEventBus, times(1)).emit(eventCaptor.capture());

        CloudEvent cloudEvent = eventCaptor.getValue();
        assertEquals("catalog.product-registered.v1", cloudEvent.getType());
        assertEquals("https://reactive-commons.org/arka", cloudEvent.getSource().toString());
    }
}
