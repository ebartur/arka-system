package pe.com.arka.notifications.usecase.notification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.notifications.model.notification.NotificationChannel;
import pe.com.arka.notifications.model.notification.NotificationLog;
import pe.com.arka.notifications.model.notification.NotificationStatus;
import pe.com.arka.notifications.model.notification.events.OrderStatusChangedEvent;
import pe.com.arka.notifications.model.notification.exceptions.InvalidNotificationException;
import pe.com.arka.notifications.model.notification.gateways.NotificationLogRepository;
import pe.com.arka.notifications.model.notification.gateways.NotificationSender;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SendOrderStatusNotificationUseCaseTest {

    @InjectMocks
    private SendOrderStatusNotificationUseCase useCase;

    @Mock
    private NotificationLogRepository notificationLogRepository;

    @Mock
    private NotificationSender notificationSender;

    @Test
    void shouldPersistSentNotificationWhenEventIsNew() {
        OrderStatusChangedEvent event = new OrderStatusChangedEvent(
                "order-1",
                "cust-1",
                "warehouse1@arka.com",
                "CART-2007",
                new BigDecimal("95000.00"),
                "CONFIRMED",
                null,
                Instant.parse("2026-04-05T16:24:03Z")
        );

        when(notificationLogRepository.findBySourceEventId("evt-1")).thenReturn(Mono.empty());
        when(notificationSender.send(any(NotificationLog.class))).thenReturn(Mono.just("SIMULATED_EMAIL_DELIVERY"));
        when(notificationLogRepository.save(any(NotificationLog.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("evt-1", "orders.status-changed.v1", event))
                .assertNext(notification -> {
                    org.assertj.core.api.Assertions.assertThat(notification.getSourceEventId()).isEqualTo("evt-1");
                    org.assertj.core.api.Assertions.assertThat(notification.getRecipient()).isEqualTo("warehouse1@arka.com");
                    org.assertj.core.api.Assertions.assertThat(notification.getChannel()).isEqualTo(NotificationChannel.EMAIL);
                    org.assertj.core.api.Assertions.assertThat(notification.getStatus()).isEqualTo(NotificationStatus.SENT);
                    org.assertj.core.api.Assertions.assertThat(notification.getRelatedEntityId()).isEqualTo("order-1");
                })
                .verifyComplete();

        verify(notificationSender).send(any(NotificationLog.class));
        verify(notificationLogRepository).save(any(NotificationLog.class));
    }

    @Test
    void shouldReturnExistingNotificationWithoutSendingAgain() {
        NotificationLog existing = NotificationLog.builder()
                .id("mongo-1")
                .sourceEventId("evt-1")
                .recipient("warehouse1@arka.com")
                .channel(NotificationChannel.EMAIL)
                .eventType("orders.status-changed.v1")
                .relatedEntityId("order-1")
                .status(NotificationStatus.SENT)
                .build();

        when(notificationLogRepository.findBySourceEventId("evt-1")).thenReturn(Mono.just(existing));

        StepVerifier.create(useCase.execute("evt-1", "orders.status-changed.v1", new OrderStatusChangedEvent(
                        "order-1",
                        "cust-1",
                        "warehouse1@arka.com",
                        "CART-2007",
                        new BigDecimal("95000.00"),
                        "CONFIRMED",
                        null,
                        Instant.parse("2026-04-05T16:24:03Z")
                )))
                .expectNext(existing)
                .verifyComplete();

        verify(notificationSender, never()).send(any(NotificationLog.class));
    }

    @Test
    void shouldRejectEventWithoutCustomerEmail() {
        assertThatThrownBy(() -> useCase.execute("evt-1", "orders.status-changed.v1", new OrderStatusChangedEvent(
                "order-1",
                "cust-1",
                "",
                "CART-2007",
                new BigDecimal("95000.00"),
                "CONFIRMED",
                null,
                Instant.now()
        )))
                .isInstanceOf(InvalidNotificationException.class)
                .hasMessage("El customerEmail es obligatorio");
    }
}
