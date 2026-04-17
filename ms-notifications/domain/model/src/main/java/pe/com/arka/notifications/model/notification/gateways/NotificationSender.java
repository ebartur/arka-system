package pe.com.arka.notifications.model.notification.gateways;

import pe.com.arka.notifications.model.notification.NotificationLog;
import reactor.core.publisher.Mono;

public interface NotificationSender {

    Mono<String> send(NotificationLog notificationLog);
}
