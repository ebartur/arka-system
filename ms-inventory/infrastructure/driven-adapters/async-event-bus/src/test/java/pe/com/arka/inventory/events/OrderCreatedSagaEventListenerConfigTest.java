package pe.com.arka.inventory.events;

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
import pe.com.arka.inventory.model.inventory.OrderStockReservationResult;
import pe.com.arka.inventory.model.inventory.events.CatalogProductRegisteredEvent;
import pe.com.arka.inventory.model.inventory.events.OrderCreatedEvent;
import pe.com.arka.inventory.model.inventory.events.OrderCreatedItemEvent;
import pe.com.arka.inventory.usecase.inventory.RegisterCatalogProductUseCase;
import pe.com.arka.inventory.usecase.inventory.ReserveStockForOrderUseCase;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderCreatedSagaEventListenerConfigTest {

    @Mock
    private ReserveStockForOrderUseCase reserveStockForOrderUseCase;
    @Mock
    private RegisterCatalogProductUseCase registerCatalogProductUseCase;

    private HandlerRegistry handlerRegistry;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = JsonMapper.builder().findAndAddModules().build();
        handlerRegistry = new OrderCreatedSagaEventListenerConfig(
                reserveStockForOrderUseCase,
                registerCatalogProductUseCase,
                objectMapper
        )
                .inventorySagaHandlerRegistry();
    }

    @Test
    void shouldRegisterOrderCreatedEventNames() {
        List<String> eventNames = handlerRegistry.getDomainEventListeners().get("app").stream()
                .map(RegisteredEventListener::path)
                .toList();

        assertThat(eventNames).contains(
                OrderCreatedSagaEventListenerConfig.CATALOG_PRODUCT_REGISTERED_EVENT,
                OrderCreatedSagaEventListenerConfig.ORDER_CREATED_EVENT,
                OrderCreatedSagaEventListenerConfig.ORDER_CREATED_LEGACY_EVENT
        );
    }

    @Test
    void shouldCompleteCatalogSyncFlow() throws Exception {
        when(registerCatalogProductUseCase.execute(any())).thenReturn(Mono.empty());

        RegisteredEventListener<?, ?> listener = handlerRegistry.getDomainEventListeners().get("app").stream()
                .filter(item -> OrderCreatedSagaEventListenerConfig.CATALOG_PRODUCT_REGISTERED_EVENT.equals(item.path()))
                .findFirst()
                .orElseThrow();

        @SuppressWarnings("unchecked")
        EventHandler<CloudEvent> handler = (EventHandler<CloudEvent>) listener.handler();

        StepVerifier.create(handler.handle(buildCatalogCloudEvent(
                        OrderCreatedSagaEventListenerConfig.CATALOG_PRODUCT_REGISTERED_EVENT,
                        new CatalogProductRegisteredEvent(
                                "prod-1",
                                "SKU-100",
                                "Producto Demo",
                                new BigDecimal("99.90"),
                                12
                        )
                )))
                .verifyComplete();

        verify(registerCatalogProductUseCase).execute(any());
    }

    @Test
    void shouldCompleteReservationFlowAfterSuccessfulReservation() throws Exception {
        when(reserveStockForOrderUseCase.execute(any())).thenReturn(Mono.just(new OrderStockReservationResult(
                "order-1",
                true,
                null,
                Instant.parse("2026-04-04T19:10:00Z")
        )));

        RegisteredEventListener<?, ?> listener = handlerRegistry.getDomainEventListeners().get("app").stream()
                .filter(item -> OrderCreatedSagaEventListenerConfig.ORDER_CREATED_EVENT.equals(item.path()))
                .findFirst()
                .orElseThrow();

        @SuppressWarnings("unchecked")
        EventHandler<CloudEvent> handler = (EventHandler<CloudEvent>) listener.handler();

        StepVerifier.create(handler.handle(buildCloudEvent(
                        OrderCreatedSagaEventListenerConfig.ORDER_CREATED_EVENT,
                        buildOrderCreatedEvent()
                )))
                .verifyComplete();

        verify(reserveStockForOrderUseCase).execute(any());
    }

    @Test
    void shouldCompleteReservationFlowAfterFailedReservation() throws Exception {
        when(reserveStockForOrderUseCase.execute(any())).thenReturn(Mono.just(new OrderStockReservationResult(
                "order-1",
                false,
                "INSUFFICIENT_STOCK",
                Instant.parse("2026-04-04T19:11:00Z")
        )));

        RegisteredEventListener<?, ?> listener = handlerRegistry.getDomainEventListeners().get("app").stream()
                .filter(item -> OrderCreatedSagaEventListenerConfig.ORDER_CREATED_EVENT.equals(item.path()))
                .findFirst()
                .orElseThrow();

        @SuppressWarnings("unchecked")
        EventHandler<CloudEvent> handler = (EventHandler<CloudEvent>) listener.handler();

        StepVerifier.create(handler.handle(buildCloudEvent(
                        OrderCreatedSagaEventListenerConfig.ORDER_CREATED_EVENT,
                        buildOrderCreatedEvent()
                )))
                .verifyComplete();

        verify(reserveStockForOrderUseCase).execute(any());
    }

    private OrderCreatedEvent buildOrderCreatedEvent() {
        return new OrderCreatedEvent(
                "order-1",
                "cust-1",
                "warehouse1@arka.com",
                "CART-1001",
                new BigDecimal("473000.00"),
                List.of(
                        new OrderCreatedItemEvent(
                                "prod-1",
                                "KB-MECH-001",
                                "Teclado Mecanico RGB",
                                2,
                                new BigDecimal("189000.00"),
                                new BigDecimal("378000.00")
                        )
                ),
                Instant.parse("2026-04-04T19:05:00Z")
        );
    }

    private CloudEvent buildCloudEvent(String type, OrderCreatedEvent event) throws Exception {
        return CloudEventBuilder.v1()
                .withId("evt-1")
                .withSource(URI.create("https://arka.com/test"))
                .withType(type)
                .withData("application/json", objectMapper.writeValueAsBytes(event))
                .build();
    }

    private CloudEvent buildCatalogCloudEvent(String type, CatalogProductRegisteredEvent event) throws Exception {
        return CloudEventBuilder.v1()
                .withId("evt-catalog-1")
                .withSource(URI.create("https://arka.com/test"))
                .withType(type)
                .withData("application/json", objectMapper.writeValueAsBytes(event))
                .build();
    }
}
