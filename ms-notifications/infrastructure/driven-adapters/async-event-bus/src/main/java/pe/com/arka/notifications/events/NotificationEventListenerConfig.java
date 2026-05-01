package pe.com.arka.notifications.events;

import io.cloudevents.CloudEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.reactivecommons.async.api.HandlerRegistry;
import org.reactivecommons.async.impl.config.annotations.EnableEventListeners;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import pe.com.arka.notifications.model.notification.events.CartAbandonedEvent;
import pe.com.arka.notifications.model.notification.events.InventoryLowStockAlertEvent;
import pe.com.arka.notifications.model.notification.events.OrderStatusChangedEvent;
import pe.com.arka.notifications.usecase.notification.SendCartAbandonedNotificationUseCase;
import pe.com.arka.notifications.usecase.notification.SendLowStockNotificationUseCase;
import pe.com.arka.notifications.usecase.notification.SendOrderStatusNotificationUseCase;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.util.logging.Level;

@Configuration
@EnableEventListeners
@RequiredArgsConstructor
@Log
public class NotificationEventListenerConfig {

    public static final String ORDER_STATUS_CHANGED_EVENT = "orders.status-changed.v1";
    public static final String ORDER_STATUS_CHANGED_LEGACY_EVENT = "OrderStatusChanged";
    public static final String LOW_STOCK_EVENT = "inventory.low-stock.v1";
    public static final String LOW_STOCK_LEGACY_EVENT = "InventoryLowStockAlert";
    public static final String CART_ABANDONED_EVENT = "cart.abandoned.v1";

    private final SendOrderStatusNotificationUseCase sendOrderStatusNotificationUseCase;
    private final SendLowStockNotificationUseCase sendLowStockNotificationUseCase;
    private final SendCartAbandonedNotificationUseCase sendCartAbandonedNotificationUseCase;
    private final ObjectMapper objectMapper;

    @Bean
    @Primary
    public HandlerRegistry notificationHandlerRegistry() {
        return HandlerRegistry.register()
                .listenCloudEvent(ORDER_STATUS_CHANGED_EVENT, event -> handleOrderStatusChanged(event, event.getType()))
                .listenCloudEvent(ORDER_STATUS_CHANGED_LEGACY_EVENT, event -> handleOrderStatusChanged(event, event.getType()))
                .listenCloudEvent(LOW_STOCK_EVENT, event -> handleLowStock(event, event.getType()))
                .listenCloudEvent(LOW_STOCK_LEGACY_EVENT, event -> handleLowStock(event, event.getType()))
                .listenCloudEvent(CART_ABANDONED_EVENT, event -> handleCartAbandoned(event, event.getType()));
    }

    private Mono<Void> handleOrderStatusChanged(CloudEvent event, String eventType) {
        return Mono.fromCallable(() -> readValue(event, OrderStatusChangedEvent.class))
                .doOnNext(data -> log.log(Level.INFO, "Received notification event {0} for orderId={1}",
                        new Object[]{eventType, data.orderId()}))
                .flatMap(data -> sendOrderStatusNotificationUseCase.execute(event.getId(), eventType, data))
                .then();
    }

    private Mono<Void> handleLowStock(CloudEvent event, String eventType) {
        return Mono.fromCallable(() -> readValue(event, InventoryLowStockAlertEvent.class))
                .doOnNext(data -> log.log(Level.INFO, "Received notification event {0} for productId={1}",
                        new Object[]{eventType, data.productId()}))
                .flatMap(data -> sendLowStockNotificationUseCase.execute(event.getId(), eventType, data))
                .then();
    }

    private Mono<Void> handleCartAbandoned(CloudEvent event, String eventType) {
        return Mono.fromCallable(() -> readValue(event, CartAbandonedEvent.class))
                .doOnNext(data -> log.log(Level.INFO, "Received notification event {0} for cartId={1}",
                        new Object[]{eventType, data.cartId()}))
                .flatMap(data -> sendCartAbandonedNotificationUseCase.execute(event.getId(), eventType, data))
                .then();
    }

    private <T> T readValue(CloudEvent event, Class<T> type) throws Exception {
        if (event.getData() == null) {
            throw new IllegalArgumentException("El CloudEvent no contiene data para " + type.getSimpleName());
        }
        return objectMapper.readValue(event.getData().toBytes(), type);
    }
}
