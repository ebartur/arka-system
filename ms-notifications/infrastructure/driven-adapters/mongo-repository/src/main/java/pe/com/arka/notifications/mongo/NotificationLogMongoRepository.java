package pe.com.arka.notifications.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

public interface NotificationLogMongoRepository extends ReactiveMongoRepository<NotificationLogDocument, String> {

    Mono<NotificationLogDocument> findBySourceEventId(String sourceEventId);
}
