package pe.com.arka.notifications.usecase.notification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.notifications.model.notification.NotificationChannel;
import pe.com.arka.notifications.model.notification.NotificationLog;
import pe.com.arka.notifications.model.notification.NotificationStatus;
import pe.com.arka.notifications.model.notification.events.InventoryLowStockAlertEvent;
import pe.com.arka.notifications.model.notification.gateways.NotificationLogRepository;
import pe.com.arka.notifications.model.notification.gateways.NotificationSender;
import pe.com.arka.notifications.model.notification.gateways.NotificationSettingsGateway;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SendLowStockNotificationUseCaseTest {

    @InjectMocks
    private SendLowStockNotificationUseCase useCase;

    @Mock
    private NotificationLogRepository notificationLogRepository;

    @Mock
    private NotificationSender notificationSender;

    @Mock
    private NotificationSettingsGateway notificationSettingsGateway;

    @Test
    void shouldPersistLowStockNotificationUsingConfiguredRecipient() {
        InventoryLowStockAlertEvent event = new InventoryLowStockAlertEvent(
                "prod-1",
                "KB-MECH-001",
                "Teclado Mecanico RGB",
                3,
                5,
                "THRESHOLD_REACHED",
                "INV-REF-1",
                Instant.parse("2026-04-05T16:30:00Z")
        );

        when(notificationSettingsGateway.lowStockRecipient()).thenReturn("+51999999999");
        when(notificationSettingsGateway.lowStockChannel()).thenReturn(NotificationChannel.SMS);
        when(notificationLogRepository.findBySourceEventId("evt-low-1")).thenReturn(Mono.empty());
        when(notificationSender.send(any(NotificationLog.class))).thenReturn(Mono.just("SIMULATED_SMS_DELIVERY"));
        when(notificationLogRepository.save(any(NotificationLog.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.execute("evt-low-1", "inventory.low-stock.v1", event))
                .assertNext(notification -> {
                    org.assertj.core.api.Assertions.assertThat(notification.getRecipient()).isEqualTo("+51999999999");
                    org.assertj.core.api.Assertions.assertThat(notification.getChannel()).isEqualTo(NotificationChannel.SMS);
                    org.assertj.core.api.Assertions.assertThat(notification.getStatus()).isEqualTo(NotificationStatus.SENT);
                    org.assertj.core.api.Assertions.assertThat(notification.getRelatedEntityId()).isEqualTo("prod-1");
                })
                .verifyComplete();
    }
}
