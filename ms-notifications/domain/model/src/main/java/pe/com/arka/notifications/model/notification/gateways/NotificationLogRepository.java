package pe.com.arka.notifications.model.notification.gateways;

import pe.com.arka.notifications.model.notification.NotificationLog;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface NotificationLogRepository {

    Mono<NotificationLog> save(NotificationLog notificationLog);

    Mono<NotificationLog> findBySourceEventId(String sourceEventId);

    Flux<NotificationLog> findAll();
}
