package pe.com.arka.orders.events;

import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import io.cloudevents.jackson.JsonCloudEventData;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.reactivecommons.api.domain.DomainEventBus;
import org.reactivecommons.async.impl.config.annotations.EnableDomainEventBus;
import org.springframework.context.annotation.Configuration;
import pe.com.arka.orders.model.events.gateways.EventsGateway;
import pe.com.arka.orders.model.order.events.OrderCreatedEvent;
import pe.com.arka.orders.model.order.events.OrderStatusChangedEvent;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.logging.Level;

import static reactor.core.publisher.Mono.from;

@Log
@RequiredArgsConstructor
@Configuration
@EnableDomainEventBus
public class ReactiveEventsGateway implements EventsGateway {
    public static final String ORDER_CREATED_EVENT = "orders.order-created.v1";
    public static final String ORDER_STATUS_CHANGED_EVENT = "orders.status-changed.v1";
    public static final String DEFAULT_EVENT_NAME = "orders.unknown-event.v1";
    public static final String EVENT_SOURCE = "https://arka.com/orders";
    private final DomainEventBus domainEventBus;
    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> emit(Object event) {
        String eventType = resolveEventType(event);
        log.log(Level.INFO, "Sending domain event: {0}: {1}", new Object[]{eventType, event});
        CloudEvent eventCloudEvent = CloudEventBuilder.v1()
                .withId(UUID.randomUUID().toString())
                .withSource(URI.create(EVENT_SOURCE))
                .withType(eventType)
                .withTime(OffsetDateTime.now())
                .withData("application/json", JsonCloudEventData.wrap(objectMapper.valueToTree(event)))
                .build();

         return from(domainEventBus.emit(eventCloudEvent));
    }

    private String resolveEventType(Object event) {
        if (event instanceof OrderCreatedEvent) {
            return ORDER_CREATED_EVENT;
        }
        if (event instanceof OrderStatusChangedEvent) {
            return ORDER_STATUS_CHANGED_EVENT;
        }
        return DEFAULT_EVENT_NAME;
    }
}