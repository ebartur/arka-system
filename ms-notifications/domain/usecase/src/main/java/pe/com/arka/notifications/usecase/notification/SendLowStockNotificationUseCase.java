package pe.com.arka.notifications.usecase.notification;

import pe.com.arka.notifications.model.notification.NotificationLog;
import pe.com.arka.notifications.model.notification.NotificationStatus;
import pe.com.arka.notifications.model.notification.events.InventoryLowStockAlertEvent;
import pe.com.arka.notifications.model.notification.exceptions.InvalidNotificationException;
import pe.com.arka.notifications.model.notification.gateways.NotificationLogRepository;
import pe.com.arka.notifications.model.notification.gateways.NotificationSender;
import pe.com.arka.notifications.model.notification.gateways.NotificationSettingsGateway;
import reactor.core.publisher.Mono;

import java.time.Instant;

public class SendLowStockNotificationUseCase {

    private final NotificationLogRepository notificationLogRepository;
    private final NotificationSender notificationSender;
    private final NotificationSettingsGateway notificationSettingsGateway;

    public SendLowStockNotificationUseCase(NotificationLogRepository notificationLogRepository,
                                           NotificationSender notificationSender,
                                           NotificationSettingsGateway notificationSettingsGateway) {
        this.notificationLogRepository = notificationLogRepository;
        this.notificationSender = notificationSender;
        this.notificationSettingsGateway = notificationSettingsGateway;
    }

    public Mono<NotificationLog> execute(String sourceEventId, String eventType, InventoryLowStockAlertEvent event) {
        validate(sourceEventId, eventType, event);
        return notificationLogRepository.findBySourceEventId(sourceEventId)
                .switchIfEmpty(Mono.defer(() -> sendAndStore(buildLowStockNotification(sourceEventId, eventType, event))));
    }

    private Mono<NotificationLog> sendAndStore(NotificationLog draft) {
        return notificationSender.send(draft)
                .map(providerResponse -> draft.toBuilder()
                        .status(NotificationStatus.SENT)
                        .providerResponse(providerResponse)
                        .sentAt(Instant.now())
                        .build())
                .onErrorResume(error -> Mono.just(draft.toBuilder()
                        .status(NotificationStatus.FAILED)
                        .providerResponse(error.getMessage())
                        .sentAt(Instant.now())
                        .build()))
                .flatMap(notificationLogRepository::save);
    }

    private NotificationLog buildLowStockNotification(String sourceEventId,
                                                      String eventType,
                                                      InventoryLowStockAlertEvent event) {
        Instant createdAt = event.occurredAt() != null ? event.occurredAt() : Instant.now();
        String subject = "Alerta de stock bajo para " + event.sku();
        String message = "El producto " + event.productName() + " quedo con stock " + event.currentStock()
                + " y umbral minimo " + event.minimumThreshold() + ". Trigger: " + event.triggerReason() + ".";
        return NotificationLog.builder()
                .sourceEventId(sourceEventId)
                .recipient(notificationSettingsGateway.lowStockRecipient())
                .channel(notificationSettingsGateway.lowStockChannel())
                .eventType(eventType)
                .relatedEntityId(event.productId())
                .subject(subject)
                .message(message)
                .status(NotificationStatus.SENT)
                .providerResponse("SIMULATED_LOW_STOCK_NOTIFICATION")
                .createdAt(createdAt)
                .sentAt(createdAt)
                .build();
    }

    private void validate(String sourceEventId, String eventType, InventoryLowStockAlertEvent event) {
        if (sourceEventId == null || sourceEventId.isBlank()) {
            throw new InvalidNotificationException("El sourceEventId es obligatorio");
        }
        if (eventType == null || eventType.isBlank()) {
            throw new InvalidNotificationException("El eventType es obligatorio");
        }
        if (event == null) {
            throw new InvalidNotificationException("El evento de stock bajo es obligatorio");
        }
        if (event.productId() == null || event.productId().isBlank()) {
            throw new InvalidNotificationException("El productId es obligatorio");
        }
        if (event.sku() == null || event.sku().isBlank()) {
            throw new InvalidNotificationException("El sku es obligatorio");
        }
        if (event.productName() == null || event.productName().isBlank()) {
            throw new InvalidNotificationException("El productName es obligatorio");
        }
        if (notificationSettingsGateway.lowStockRecipient() == null || notificationSettingsGateway.lowStockRecipient().isBlank()) {
            throw new InvalidNotificationException("El destinatario de stock bajo es obligatorio");
        }
    }
}
