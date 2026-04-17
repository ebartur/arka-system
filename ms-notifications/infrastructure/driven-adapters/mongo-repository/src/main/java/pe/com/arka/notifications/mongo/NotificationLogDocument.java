package pe.com.arka.notifications.mongo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import pe.com.arka.notifications.model.notification.NotificationChannel;
import pe.com.arka.notifications.model.notification.NotificationStatus;

import java.time.Instant;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "notifications_log")
public class NotificationLogDocument {
    @Id
    private String id;
    private String sourceEventId;
    private String recipient;
    private NotificationChannel channel;
    private String eventType;
    private String relatedEntityId;
    private String subject;
    private String message;
    private NotificationStatus status;
    private String providerResponse;
    private Instant createdAt;
    private Instant sentAt;
}
