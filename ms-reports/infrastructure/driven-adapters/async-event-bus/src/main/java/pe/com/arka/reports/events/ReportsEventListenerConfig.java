package pe.com.arka.reports.events;

import io.cloudevents.CloudEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.reactivecommons.async.api.HandlerRegistry;
import org.reactivecommons.async.impl.config.annotations.EnableEventListeners;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import pe.com.arka.reports.model.report.events.OrderCreatedReportEvent;
import pe.com.arka.reports.model.report.events.OrderStatusChangedReportEvent;
import pe.com.arka.reports.usecase.report.RegisterOrderCreatedUseCase;
import pe.com.arka.reports.usecase.report.RegisterOrderStatusChangedUseCase;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.util.logging.Level;

@Configuration
@EnableEventListeners
@RequiredArgsConstructor
@Log
public class ReportsEventListenerConfig {

    public static final String ORDER_CREATED_EVENT = "orders.order-created.v1";
    public static final String ORDER_CREATED_LEGACY_EVENT = "OrderCreated";
    public static final String ORDER_STATUS_CHANGED_EVENT = "orders.status-changed.v1";
    public static final String ORDER_STATUS_CHANGED_LEGACY_EVENT = "OrderStatusChanged";

    private final RegisterOrderCreatedUseCase registerOrderCreatedUseCase;
    private final RegisterOrderStatusChangedUseCase registerOrderStatusChangedUseCase;
    private final ObjectMapper objectMapper;

    @Bean
    @Primary
    public HandlerRegistry reportsHandlerRegistry() {
        return HandlerRegistry.register()
                .listenCloudEvent(ORDER_CREATED_EVENT, event -> handleOrderCreated(event, event.getType()))
                .listenCloudEvent(ORDER_CREATED_LEGACY_EVENT, event -> handleOrderCreated(event, event.getType()))
                .listenCloudEvent(ORDER_STATUS_CHANGED_EVENT, event -> handleOrderStatusChanged(event, event.getType()))
                .listenCloudEvent(ORDER_STATUS_CHANGED_LEGACY_EVENT, event -> handleOrderStatusChanged(event, event.getType()));
    }

    private Mono<Void> handleOrderCreated(CloudEvent event, String eventType) {
        return Mono.fromCallable(() -> readValue(event, OrderCreatedReportEvent.class))
                .doOnNext(data -> log.log(Level.INFO, "Received report event {0} for orderId={1}",
                        new Object[]{eventType, data.orderId()}))
                .flatMap(registerOrderCreatedUseCase::execute)
                .then();
    }

    private Mono<Void> handleOrderStatusChanged(CloudEvent event, String eventType) {
        return Mono.fromCallable(() -> readValue(event, OrderStatusChangedReportEvent.class))
                .doOnNext(data -> log.log(Level.INFO, "Received report event {0} for orderId={1}",
                        new Object[]{eventType, data.orderId()}))
                .flatMap(registerOrderStatusChangedUseCase::execute)
                .then();
    }

    private <T> T readValue(CloudEvent event, Class<T> type) throws Exception {
        if (event.getData() == null) {
            throw new IllegalArgumentException("El CloudEvent no contiene data para " + type.getSimpleName());
        }
        return objectMapper.readValue(event.getData().toBytes(), type);
    }
}
