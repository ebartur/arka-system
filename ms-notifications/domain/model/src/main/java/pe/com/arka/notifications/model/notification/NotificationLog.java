package pe.com.arka.notifications.model.notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class NotificationLog {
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
