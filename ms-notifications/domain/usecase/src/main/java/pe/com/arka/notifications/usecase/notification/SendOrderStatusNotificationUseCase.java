package pe.com.arka.notifications.usecase.notification;

import pe.com.arka.notifications.model.notification.NotificationChannel;
import pe.com.arka.notifications.model.notification.NotificationLog;
import pe.com.arka.notifications.model.notification.NotificationStatus;
import pe.com.arka.notifications.model.notification.events.OrderStatusChangedEvent;
import pe.com.arka.notifications.model.notification.exceptions.InvalidNotificationException;
import pe.com.arka.notifications.model.notification.gateways.NotificationLogRepository;
import pe.com.arka.notifications.model.notification.gateways.NotificationSender;
import reactor.core.publisher.Mono;

import java.time.Instant;

public class SendOrderStatusNotificationUseCase {

    private final NotificationLogRepository notificationLogRepository;
    private final NotificationSender notificationSender;

    public SendOrderStatusNotificationUseCase(NotificationLogRepository notificationLogRepository,
                                              NotificationSender notificationSender) {
        this.notificationLogRepository = notificationLogRepository;
        this.notificationSender = notificationSender;
    }

    public Mono<NotificationLog> execute(String sourceEventId, String eventType, OrderStatusChangedEvent event) {
        validate(sourceEventId, eventType, event);
        return notificationLogRepository.findBySourceEventId(sourceEventId)
                .switchIfEmpty(Mono.defer(() -> sendAndStore(buildOrderNotification(sourceEventId, eventType, event))));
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

    private NotificationLog buildOrderNotification(String sourceEventId, String eventType, OrderStatusChangedEvent event) {
        Instant createdAt = event.occurredAt() != null ? event.occurredAt() : Instant.now();
        String subject = buildSubject(event);
        String message = buildMessage(event);
        return NotificationLog.builder()
                .sourceEventId(sourceEventId)
                .recipient(event.customerEmail())
                .channel(NotificationChannel.EMAIL)
                .eventType(eventType)
                .relatedEntityId(event.orderId())
                .subject(subject)
                .message(message)
                .status(NotificationStatus.SENT)
                .providerResponse("SIMULATED_EMAIL_DELIVERY")
                .createdAt(createdAt)
                .sentAt(createdAt)
                .build();
    }

    private String buildSubject(OrderStatusChangedEvent event) {
        return switch (normalize(event.status())) {
            case "CONFIRMED" -> "Orden " + event.reference() + " confirmada";
            case "CANCELLED" -> "Orden " + event.reference() + " cancelada";
            default -> "Actualizacion de orden " + event.reference();
        };
    }

    private String buildMessage(OrderStatusChangedEvent event) {
        return switch (normalize(event.status())) {
            case "CONFIRMED" -> "Tu orden " + event.reference() + " fue confirmada y ya puede continuar con el despacho.";
            case "CANCELLED" -> "Tu orden " + event.reference() + " fue cancelada." +
                    (event.reason() == null || event.reason().isBlank() ? "" : " Motivo: " + event.reason() + ".");
            default -> "Tu orden " + event.reference() + " cambio al estado " + normalize(event.status()) + ".";
        };
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase();
    }

    private void validate(String sourceEventId, String eventType, OrderStatusChangedEvent event) {
        if (sourceEventId == null || sourceEventId.isBlank()) {
            throw new InvalidNotificationException("El sourceEventId es obligatorio");
        }
        if (eventType == null || eventType.isBlank()) {
            throw new InvalidNotificationException("El eventType es obligatorio");
        }
        if (event == null) {
            throw new InvalidNotificationException("El evento de cambio de estado es obligatorio");
        }
        if (event.orderId() == null || event.orderId().isBlank()) {
            throw new InvalidNotificationException("El orderId es obligatorio");
        }
        if (event.customerEmail() == null || event.customerEmail().isBlank()) {
            throw new InvalidNotificationException("El customerEmail es obligatorio");
        }
        if (event.reference() == null || event.reference().isBlank()) {
            throw new InvalidNotificationException("La referencia es obligatoria");
        }
        if (event.status() == null || event.status().isBlank()) {
            throw new InvalidNotificationException("El status es obligatorio");
        }
    }
}
