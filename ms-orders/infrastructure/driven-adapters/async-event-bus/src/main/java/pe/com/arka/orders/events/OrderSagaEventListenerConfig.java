package pe.com.arka.orders.events;

import io.cloudevents.CloudEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.reactivecommons.async.api.HandlerRegistry;
import org.reactivecommons.async.impl.config.annotations.EnableEventListeners;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import pe.com.arka.orders.model.order.events.StockRejectedEvent;
import pe.com.arka.orders.model.order.events.StockReservedEvent;
import pe.com.arka.orders.usecase.order.HandleStockRejectedUseCase;
import pe.com.arka.orders.usecase.order.HandleStockReservedUseCase;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.util.logging.Level;

@Configuration
@EnableEventListeners
@RequiredArgsConstructor
@Log
public class OrderSagaEventListenerConfig {

    public static final String STOCK_RESERVED_EVENT = "inventory.stock-reserved.v1";
    public static final String STOCK_RESERVED_LEGACY_EVENT = "StockReserved";
    public static final String STOCK_REJECTED_EVENT = "inventory.stock-rejected.v1";
    public static final String STOCK_REJECTED_LEGACY_EVENT = "StockRejected";

    private final HandleStockReservedUseCase handleStockReservedUseCase;
    private final HandleStockRejectedUseCase handleStockRejectedUseCase;
    private final ObjectMapper objectMapper;

    @Bean
    @Primary
    public HandlerRegistry orderSagaHandlerRegistry() {
        return HandlerRegistry.register()
                .listenCloudEvent(STOCK_RESERVED_EVENT, event -> handleStockReserved(event, event.getType()))
                .listenCloudEvent(STOCK_RESERVED_LEGACY_EVENT, event -> handleStockReserved(event, event.getType()))
                .listenCloudEvent(STOCK_REJECTED_EVENT, event -> handleStockRejected(event, event.getType()))
                .listenCloudEvent(STOCK_REJECTED_LEGACY_EVENT, event -> handleStockRejected(event, event.getType()));
    }

    private Mono<Void> handleStockReserved(CloudEvent event, String eventName) {
        return Mono.fromCallable(() -> readValue(event, StockReservedEvent.class))
                .doOnNext(data -> log.log(Level.INFO, "Received domain event {0} for orderId={1}",
                        new Object[]{eventName, data.orderId()}))
                .flatMap(data -> handleStockReservedUseCase.execute(data.orderId()))
                .then();
    }

    private Mono<Void> handleStockRejected(CloudEvent event, String eventName) {
        return Mono.fromCallable(() -> readValue(event, StockRejectedEvent.class))
                .doOnNext(data -> log.log(Level.INFO, "Received domain event {0} for orderId={1}",
                        new Object[]{eventName, data.orderId()}))
                .flatMap(data -> handleStockRejectedUseCase.execute(data.orderId(), data.reason()))
                .then();
    }

    private <T> T readValue(CloudEvent event, Class<T> type) throws Exception {
        if (event.getData() == null) {
            throw new IllegalArgumentException("El CloudEvent no contiene data para " + type.getSimpleName());
        }
        return objectMapper.readValue(event.getData().toBytes(), type);
    }
}
