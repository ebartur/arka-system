package pe.com.arka.inventory.events;

import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import io.cloudevents.jackson.JsonCloudEventData;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.reactivecommons.api.domain.DomainEventBus;
import org.reactivecommons.async.impl.config.annotations.EnableDomainEventBus;
import org.springframework.context.annotation.Configuration;
import pe.com.arka.inventory.model.events.gateways.EventsGateway;
import pe.com.arka.inventory.model.inventory.events.InventoryLowStockAlertEvent;
import pe.com.arka.inventory.model.inventory.events.InventoryStockAdjustedEvent;
import pe.com.arka.inventory.model.inventory.events.StockRejectedEvent;
import pe.com.arka.inventory.model.inventory.events.StockReservedEvent;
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

    public static final String STOCK_ADJUSTED_EVENT = "inventory.stock-adjusted.v1";
    public static final String LOW_STOCK_EVENT = "inventory.low-stock.v1";
    public static final String STOCK_RESERVED_EVENT = "inventory.stock-reserved.v1";
    public static final String STOCK_REJECTED_EVENT = "inventory.stock-rejected.v1";
    public static final String DEFAULT_EVENT_NAME = "inventory.unknown-event.v1";
    public static final String EVENT_SOURCE = "https://arka.com/inventory";

    private final DomainEventBus domainEventBus;
    private final ObjectMapper objectMapper;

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
        if (event instanceof InventoryStockAdjustedEvent) {
            return STOCK_ADJUSTED_EVENT;
        }
        if (event instanceof InventoryLowStockAlertEvent) {
            return LOW_STOCK_EVENT;
        }
        if (event instanceof StockReservedEvent) {
            return STOCK_RESERVED_EVENT;
        }
        if (event instanceof StockRejectedEvent) {
            return STOCK_REJECTED_EVENT;
        }
        return DEFAULT_EVENT_NAME;
    }
}
