package pe.com.arka.notifications.usecase.notification;

import pe.com.arka.notifications.model.notification.NotificationChannel;
import pe.com.arka.notifications.model.notification.NotificationLog;
import pe.com.arka.notifications.model.notification.NotificationStatus;
import pe.com.arka.notifications.model.notification.events.CartAbandonedEvent;
import pe.com.arka.notifications.model.notification.exceptions.InvalidNotificationException;
import pe.com.arka.notifications.model.notification.gateways.NotificationLogRepository;
import pe.com.arka.notifications.model.notification.gateways.NotificationSender;
import reactor.core.publisher.Mono;

import java.time.Instant;

public class SendCartAbandonedNotificationUseCase {

    private final NotificationLogRepository notificationLogRepository;
    private final NotificationSender notificationSender;

    public SendCartAbandonedNotificationUseCase(NotificationLogRepository notificationLogRepository,
                                                NotificationSender notificationSender) {
        this.notificationLogRepository = notificationLogRepository;
        this.notificationSender = notificationSender;
    }

    public Mono<NotificationLog> execute(String sourceEventId, String eventType, CartAbandonedEvent event) {
        validate(sourceEventId, eventType, event);
        return notificationLogRepository.findBySourceEventId(sourceEventId)
                .switchIfEmpty(Mono.defer(() -> sendAndStore(buildNotification(sourceEventId, eventType, event))));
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

    private NotificationLog buildNotification(String sourceEventId, String eventType, CartAbandonedEvent event) {
        Instant createdAt = event.occurredAt() != null ? event.occurredAt() : Instant.now();
        String subject = "Carrito pendiente de compra";
        String message = "Tu carrito sigue esperando por ti con " + event.itemCount()
                + " item(s) y un total de " + event.totalAmount() + ".";
        return NotificationLog.builder()
                .sourceEventId(sourceEventId)
                .recipient(event.customerEmail())
                .channel(NotificationChannel.EMAIL)
                .eventType(eventType)
                .relatedEntityId(event.cartId())
                .subject(subject)
                .message(message)
                .status(NotificationStatus.SENT)
                .providerResponse("SIMULATED_EMAIL_DELIVERY")
                .createdAt(createdAt)
                .sentAt(createdAt)
                .build();
    }

    private void validate(String sourceEventId, String eventType, CartAbandonedEvent event) {
        if (sourceEventId == null || sourceEventId.isBlank()) {
            throw new InvalidNotificationException("El sourceEventId es obligatorio");
        }
        if (eventType == null || eventType.isBlank()) {
            throw new InvalidNotificationException("El eventType es obligatorio");
        }
        if (event == null) {
            throw new InvalidNotificationException("El evento de carrito abandonado es obligatorio");
        }
        if (event.cartId() == null || event.cartId().isBlank()) {
            throw new InvalidNotificationException("El cartId es obligatorio");
        }
        if (event.customerEmail() == null || event.customerEmail().isBlank()) {
            throw new InvalidNotificationException("El customerEmail es obligatorio");
        }
    }
}
