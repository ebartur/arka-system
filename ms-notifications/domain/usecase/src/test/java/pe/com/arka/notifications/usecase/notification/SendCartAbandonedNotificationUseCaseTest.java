package pe.com.arka.notifications.usecase.notification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.notifications.model.notification.NotificationChannel;
import pe.com.arka.notifications.model.notification.NotificationLog;
import pe.com.arka.notifications.model.notification.NotificationStatus;
import pe.com.arka.notifications.model.notification.events.CartAbandonedEvent;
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
class SendCartAbandonedNotificationUseCaseTest {

    @InjectMocks
    private SendCartAbandonedNotificationUseCase useCase;

    @Mock
    private NotificationLogRepository notificationLogRepository;

    @Mock
    private NotificationSender notificationSender;

    @Test
    void shouldSendAndPersistCartAbandonedNotification() {
        CartAbandonedEvent event = validEvent();

        when(notificationLogRepository.findBySourceEventId("evt-cart-1")).thenReturn(Mono.empty());
        when(notificationSender.send(any(NotificationLog.class))).thenReturn(Mono.just("SIMULATED_EMAIL_DELIVERY"));
        when(notificationLogRepository.save(any(NotificationLog.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("evt-cart-1", "cart.abandoned.v1", event))
                .assertNext(notification -> {
                    org.assertj.core.api.Assertions.assertThat(notification.getSourceEventId()).isEqualTo("evt-cart-1");
                    org.assertj.core.api.Assertions.assertThat(notification.getRecipient()).isEqualTo("tester@arka.com");
                    org.assertj.core.api.Assertions.assertThat(notification.getChannel()).isEqualTo(NotificationChannel.EMAIL);
                    org.assertj.core.api.Assertions.assertThat(notification.getStatus()).isEqualTo(NotificationStatus.SENT);
                    org.assertj.core.api.Assertions.assertThat(notification.getRelatedEntityId()).isEqualTo("cart-1");
                    org.assertj.core.api.Assertions.assertThat(notification.getMessage()).contains("3 item(s)");
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnExistingNotificationWithoutSendingAgain() {
        NotificationLog existing = NotificationLog.builder()
                .id("mongo-1")
                .sourceEventId("evt-cart-1")
                .recipient("tester@arka.com")
                .channel(NotificationChannel.EMAIL)
                .eventType("cart.abandoned.v1")
                .relatedEntityId("cart-1")
                .status(NotificationStatus.SENT)
                .build();

        when(notificationLogRepository.findBySourceEventId("evt-cart-1")).thenReturn(Mono.just(existing));

        StepVerifier.create(useCase.execute("evt-cart-1", "cart.abandoned.v1", validEvent()))
                .expectNext(existing)
                .verifyComplete();

        verify(notificationSender, never()).send(any(NotificationLog.class));
    }

    @Test
    void shouldPersistFailedNotificationWhenSenderFails() {
        when(notificationLogRepository.findBySourceEventId("evt-cart-1")).thenReturn(Mono.empty());
        when(notificationSender.send(any(NotificationLog.class))).thenReturn(Mono.error(new IllegalStateException("smtp down")));
        when(notificationLogRepository.save(any(NotificationLog.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("evt-cart-1", "cart.abandoned.v1", validEvent()))
                .assertNext(notification -> {
                    org.assertj.core.api.Assertions.assertThat(notification.getStatus()).isEqualTo(NotificationStatus.FAILED);
                    org.assertj.core.api.Assertions.assertThat(notification.getProviderResponse()).isEqualTo("smtp down");
                })
                .verifyComplete();
    }

    @Test
    void shouldRejectEventWithoutCustomerEmail() {
        assertThatThrownBy(() -> useCase.execute("evt-cart-1", "cart.abandoned.v1", new CartAbandonedEvent(
                "cart-1",
                "cust-1",
                "",
                3,
                new BigDecimal("120.00"),
                Instant.parse("2026-04-30T10:00:00Z")
        )))
                .isInstanceOf(InvalidNotificationException.class)
                .hasMessage("El customerEmail es obligatorio");
    }

    private CartAbandonedEvent validEvent() {
        return new CartAbandonedEvent(
                "cart-1",
                "cust-1",
                "tester@arka.com",
                3,
                new BigDecimal("120.00"),
                Instant.parse("2026-04-30T10:00:00Z")
        );
    }
}
