package pe.com.arka.notifications.events;

import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.async.api.HandlerRegistry;
import org.reactivecommons.async.api.handlers.EventHandler;
import org.reactivecommons.async.api.handlers.registered.RegisteredEventListener;
import pe.com.arka.notifications.model.notification.NotificationLog;
import pe.com.arka.notifications.model.notification.NotificationStatus;
import pe.com.arka.notifications.model.notification.events.CartAbandonedEvent;
import pe.com.arka.notifications.model.notification.events.InventoryLowStockAlertEvent;
import pe.com.arka.notifications.model.notification.events.OrderStatusChangedEvent;
import pe.com.arka.notifications.usecase.notification.SendCartAbandonedNotificationUseCase;
import pe.com.arka.notifications.usecase.notification.SendLowStockNotificationUseCase;
import pe.com.arka.notifications.usecase.notification.SendOrderStatusNotificationUseCase;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationEventListenerConfigTest {

    @Mock
    private SendOrderStatusNotificationUseCase sendOrderStatusNotificationUseCase;

    @Mock
    private SendLowStockNotificationUseCase sendLowStockNotificationUseCase;

    @Mock
    private SendCartAbandonedNotificationUseCase sendCartAbandonedNotificationUseCase;

    private HandlerRegistry handlerRegistry;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = JsonMapper.builder().findAndAddModules().build();
        handlerRegistry = new NotificationEventListenerConfig(
                sendOrderStatusNotificationUseCase,
                sendLowStockNotificationUseCase,
                sendCartAbandonedNotificationUseCase,
                objectMapper
        ).notificationHandlerRegistry();
    }

    @Test
    void shouldRegisterExpectedEventNames() {
        List<String> eventNames = handlerRegistry.getDomainEventListeners().get("app").stream()
                .map(RegisteredEventListener::path)
                .toList();

        assertThat(eventNames).contains(
                NotificationEventListenerConfig.ORDER_STATUS_CHANGED_EVENT,
                NotificationEventListenerConfig.ORDER_STATUS_CHANGED_LEGACY_EVENT,
                NotificationEventListenerConfig.LOW_STOCK_EVENT,
                NotificationEventListenerConfig.LOW_STOCK_LEGACY_EVENT,
                NotificationEventListenerConfig.CART_ABANDONED_EVENT
        );
    }

    @Test
    void shouldDelegateOrderStatusEventToUseCase() throws Exception {
        when(sendOrderStatusNotificationUseCase.execute(
                org.mockito.ArgumentMatchers.eq("evt-1"),
                org.mockito.ArgumentMatchers.eq(NotificationEventListenerConfig.ORDER_STATUS_CHANGED_EVENT),
                org.mockito.ArgumentMatchers.any(OrderStatusChangedEvent.class)
        )).thenReturn(Mono.just(NotificationLog.builder().status(NotificationStatus.SENT).build()));

        RegisteredEventListener<?, ?> listener = handlerRegistry.getDomainEventListeners().get("app").stream()
                .filter(item -> NotificationEventListenerConfig.ORDER_STATUS_CHANGED_EVENT.equals(item.path()))
                .findFirst()
                .orElseThrow();

        @SuppressWarnings("unchecked")
        EventHandler<CloudEvent> handler = (EventHandler<CloudEvent>) listener.handler();

        StepVerifier.create(handler.handle(buildCloudEvent(
                        "evt-1",
                        NotificationEventListenerConfig.ORDER_STATUS_CHANGED_EVENT,
                        new OrderStatusChangedEvent(
                                "order-1",
                                "cust-1",
                                "warehouse1@arka.com",
                                "CART-2007",
                                new BigDecimal("95000.00"),
                                "CONFIRMED",
                                null,
                                Instant.parse("2026-04-05T16:24:03Z")
                        )
                )))
                .verifyComplete();

        verify(sendOrderStatusNotificationUseCase).execute(
                org.mockito.ArgumentMatchers.eq("evt-1"),
                org.mockito.ArgumentMatchers.eq(NotificationEventListenerConfig.ORDER_STATUS_CHANGED_EVENT),
                org.mockito.ArgumentMatchers.any(OrderStatusChangedEvent.class)
        );
    }

    @Test
    void shouldDelegateLowStockEventToUseCase() throws Exception {
        when(sendLowStockNotificationUseCase.execute(
                org.mockito.ArgumentMatchers.eq("evt-low-1"),
                org.mockito.ArgumentMatchers.eq(NotificationEventListenerConfig.LOW_STOCK_EVENT),
                org.mockito.ArgumentMatchers.any(InventoryLowStockAlertEvent.class)
        )).thenReturn(Mono.just(NotificationLog.builder().status(NotificationStatus.SENT).build()));

        RegisteredEventListener<?, ?> listener = handlerRegistry.getDomainEventListeners().get("app").stream()
                .filter(item -> NotificationEventListenerConfig.LOW_STOCK_EVENT.equals(item.path()))
                .findFirst()
                .orElseThrow();

        @SuppressWarnings("unchecked")
        EventHandler<CloudEvent> handler = (EventHandler<CloudEvent>) listener.handler();

        StepVerifier.create(handler.handle(buildCloudEvent(
                        "evt-low-1",
                        NotificationEventListenerConfig.LOW_STOCK_EVENT,
                        new InventoryLowStockAlertEvent(
                                "prod-1",
                                "KB-MECH-001",
                                "Teclado Mecanico RGB",
                                3,
                                5,
                                "THRESHOLD_REACHED",
                                "INV-REF-1",
                                Instant.parse("2026-04-05T16:30:00Z")
                        )
                )))
                .verifyComplete();

        verify(sendLowStockNotificationUseCase).execute(
                org.mockito.ArgumentMatchers.eq("evt-low-1"),
                org.mockito.ArgumentMatchers.eq(NotificationEventListenerConfig.LOW_STOCK_EVENT),
                org.mockito.ArgumentMatchers.any(InventoryLowStockAlertEvent.class)
        );
    }

    @Test
    void shouldDelegateCartAbandonedEventToUseCase() throws Exception {
        when(sendCartAbandonedNotificationUseCase.execute(
                org.mockito.ArgumentMatchers.eq("evt-cart-1"),
                org.mockito.ArgumentMatchers.eq(NotificationEventListenerConfig.CART_ABANDONED_EVENT),
                org.mockito.ArgumentMatchers.any(CartAbandonedEvent.class)
        )).thenReturn(Mono.just(NotificationLog.builder().status(NotificationStatus.SENT).build()));

        RegisteredEventListener<?, ?> listener = handlerRegistry.getDomainEventListeners().get("app").stream()
                .filter(item -> NotificationEventListenerConfig.CART_ABANDONED_EVENT.equals(item.path()))
                .findFirst()
                .orElseThrow();

        @SuppressWarnings("unchecked")
        EventHandler<CloudEvent> handler = (EventHandler<CloudEvent>) listener.handler();

        StepVerifier.create(handler.handle(buildCloudEvent(
                        "evt-cart-1",
                        NotificationEventListenerConfig.CART_ABANDONED_EVENT,
                        new CartAbandonedEvent(
                                "cart-1",
                                "cust-1",
                                "warehouse1@arka.com",
                                1,
                                new BigDecimal("95000.00"),
                                Instant.parse("2026-04-06T23:07:24Z")
                        )
                )))
                .verifyComplete();

        verify(sendCartAbandonedNotificationUseCase).execute(
                org.mockito.ArgumentMatchers.eq("evt-cart-1"),
                org.mockito.ArgumentMatchers.eq(NotificationEventListenerConfig.CART_ABANDONED_EVENT),
                org.mockito.ArgumentMatchers.any(CartAbandonedEvent.class)
        );
    }

    private CloudEvent buildCloudEvent(String id, String type, Object event) throws Exception {
        return CloudEventBuilder.v1()
                .withId(id)
                .withSource(URI.create("https://arka.com/test"))
                .withType(type)
                .withData("application/json", objectMapper.writeValueAsBytes(event))
                .build();
    }
}
