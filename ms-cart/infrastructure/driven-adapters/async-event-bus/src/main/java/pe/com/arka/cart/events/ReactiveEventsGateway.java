package pe.com.arka.cart.events;

import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import io.cloudevents.jackson.JsonCloudEventData;
import org.reactivecommons.api.domain.DomainEventBus;
import org.reactivecommons.async.impl.config.annotations.EnableDomainEventBus;
import org.springframework.context.annotation.Configuration;
import pe.com.arka.cart.model.cart.CartAbandonedEvent;
import pe.com.arka.cart.model.events.gateways.EventsGateway;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

import static reactor.core.publisher.Mono.from;

@Configuration
@EnableDomainEventBus
public class ReactiveEventsGateway implements EventsGateway {

    public static final String CART_ABANDONED_EVENT = "cart.abandoned.v1";
    public static final String DEFAULT_EVENT_NAME = "cart.unknown-event.v1";
    public static final String EVENT_SOURCE = "https://arka.com/cart";

    private static final Logger log = Logger.getLogger(ReactiveEventsGateway.class.getName());

    private final DomainEventBus domainEventBus;
    private final ObjectMapper objectMapper;

    public ReactiveEventsGateway(DomainEventBus domainEventBus, ObjectMapper objectMapper) {
        this.domainEventBus = domainEventBus;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> emit(Object event) {
        String eventType = resolveEventType(event);
        log.log(Level.INFO, "Sending domain event: {0}: {1}", new Object[]{eventType, event});
        CloudEvent cloudEvent = CloudEventBuilder.v1()
                .withId(UUID.randomUUID().toString())
                .withSource(URI.create(EVENT_SOURCE))
                .withType(eventType)
                .withTime(OffsetDateTime.now())
                .withData("application/json", JsonCloudEventData.wrap(objectMapper.valueToTree(event)))
                .build();

        return from(domainEventBus.emit(cloudEvent));
    }

    private String resolveEventType(Object event) {
        if (event instanceof CartAbandonedEvent) {
            return CART_ABANDONED_EVENT;
        }
        return DEFAULT_EVENT_NAME;
    }
}
