package pe.com.arka.inventory.events;

import io.cloudevents.CloudEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.reactivecommons.async.api.HandlerRegistry;
import org.reactivecommons.async.impl.config.annotations.EnableEventListeners;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import pe.com.arka.inventory.model.inventory.OrderStockReservationCommand;
import pe.com.arka.inventory.model.inventory.OrderStockReservationItem;
import pe.com.arka.inventory.model.inventory.CatalogProductRegistrationCommand;
import pe.com.arka.inventory.model.inventory.events.CatalogProductRegisteredEvent;
import pe.com.arka.inventory.model.inventory.events.OrderCreatedEvent;
import pe.com.arka.inventory.usecase.inventory.RegisterCatalogProductUseCase;
import pe.com.arka.inventory.usecase.inventory.ReserveStockForOrderUseCase;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.util.logging.Level;

@Configuration
@EnableEventListeners
@RequiredArgsConstructor
@Log
public class OrderCreatedSagaEventListenerConfig {

    public static final String ORDER_CREATED_EVENT = "orders.order-created.v1";
    public static final String ORDER_CREATED_LEGACY_EVENT = "OrderCreated";
    public static final String CATALOG_PRODUCT_REGISTERED_EVENT = "catalog.product-registered.v1";

    private final ReserveStockForOrderUseCase reserveStockForOrderUseCase;
    private final RegisterCatalogProductUseCase registerCatalogProductUseCase;
    private final ObjectMapper objectMapper;

    @Bean
    @Primary
    public HandlerRegistry inventorySagaHandlerRegistry() {
        return HandlerRegistry.register()
                .listenCloudEvent(CATALOG_PRODUCT_REGISTERED_EVENT, event -> handleCatalogProductRegistered(event, event.getType()))
                .listenCloudEvent(ORDER_CREATED_EVENT, event -> handleOrderCreated(event, event.getType()))
                .listenCloudEvent(ORDER_CREATED_LEGACY_EVENT, event -> handleOrderCreated(event, event.getType()));
    }

    private Mono<Void> handleOrderCreated(CloudEvent cloudEvent, String eventName) {
        return Mono.fromCallable(() -> readEvent(cloudEvent))
                .doOnNext(event -> log.log(Level.INFO, "Received domain event {0} for orderId={1}",
                        new Object[]{eventName, event.orderId()}))
                .map(this::toCommand)
                .flatMap(reserveStockForOrderUseCase::execute)
                .then();
    }

    private Mono<Void> handleCatalogProductRegistered(CloudEvent cloudEvent, String eventName) {
        return Mono.fromCallable(() -> readCatalogEvent(cloudEvent))
                .doOnNext(event -> log.log(Level.INFO, "Received domain event {0} for productId={1}",
                        new Object[]{eventName, event.productId()}))
                .map(this::toCatalogCommand)
                .flatMap(registerCatalogProductUseCase::execute)
                .then();
    }

    private OrderCreatedEvent readEvent(CloudEvent cloudEvent) throws Exception {
        if (cloudEvent.getData() == null) {
            throw new IllegalArgumentException("El CloudEvent no contiene data para OrderCreatedEvent");
        }
        return objectMapper.readValue(cloudEvent.getData().toBytes(), OrderCreatedEvent.class);
    }

    private CatalogProductRegisteredEvent readCatalogEvent(CloudEvent cloudEvent) throws Exception {
        if (cloudEvent.getData() == null) {
            throw new IllegalArgumentException("El CloudEvent no contiene data para CatalogProductRegisteredEvent");
        }
        return objectMapper.readValue(cloudEvent.getData().toBytes(), CatalogProductRegisteredEvent.class);
    }

    private OrderStockReservationCommand toCommand(OrderCreatedEvent event) {
        return new OrderStockReservationCommand(
                event.orderId(),
                event.reference(),
                event.items().stream()
                        .map(item -> new OrderStockReservationItem(
                                item.productId(),
                                item.sku(),
                                item.productName(),
                                item.quantity()
                        ))
                        .toList()
        );
    }

    private CatalogProductRegistrationCommand toCatalogCommand(CatalogProductRegisteredEvent event) {
        return new CatalogProductRegistrationCommand(
                event.productId(),
                event.sku(),
                event.name(),
                event.price(),
                event.stock()
        );
    }
}
