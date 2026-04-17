package pe.com.arka.notifications.mongo;

import org.springframework.stereotype.Repository;
import pe.com.arka.notifications.model.notification.NotificationLog;
import pe.com.arka.notifications.model.notification.gateways.NotificationLogRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class NotificationLogMongoRepositoryAdapter implements NotificationLogRepository {

    private final NotificationLogMongoRepository repository;

    public NotificationLogMongoRepositoryAdapter(NotificationLogMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<NotificationLog> save(NotificationLog notificationLog) {
        return repository.save(toDocument(notificationLog))
                .map(this::toDomain);
    }

    @Override
    public Mono<NotificationLog> findBySourceEventId(String sourceEventId) {
        return repository.findBySourceEventId(sourceEventId)
                .map(this::toDomain);
    }

    @Override
    public Flux<NotificationLog> findAll() {
        return repository.findAll()
                .map(this::toDomain);
    }

    private NotificationLogDocument toDocument(NotificationLog notificationLog) {
        return NotificationLogDocument.builder()
                .id(notificationLog.getId())
                .sourceEventId(notificationLog.getSourceEventId())
                .recipient(notificationLog.getRecipient())
                .channel(notificationLog.getChannel())
                .eventType(notificationLog.getEventType())
                .relatedEntityId(notificationLog.getRelatedEntityId())
                .subject(notificationLog.getSubject())
                .message(notificationLog.getMessage())
                .status(notificationLog.getStatus())
                .providerResponse(notificationLog.getProviderResponse())
                .createdAt(notificationLog.getCreatedAt())
                .sentAt(notificationLog.getSentAt())
                .build();
    }

    private NotificationLog toDomain(NotificationLogDocument document) {
        return NotificationLog.builder()
                .id(document.getId())
                .sourceEventId(document.getSourceEventId())
                .recipient(document.getRecipient())
                .channel(document.getChannel())
                .eventType(document.getEventType())
                .relatedEntityId(document.getRelatedEntityId())
                .subject(document.getSubject())
                .message(document.getMessage())
                .status(document.getStatus())
                .providerResponse(document.getProviderResponse())
                .createdAt(document.getCreatedAt())
                .sentAt(document.getSentAt())
                .build();
    }
}
