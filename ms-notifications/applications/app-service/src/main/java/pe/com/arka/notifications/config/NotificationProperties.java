package pe.com.arka.notifications.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import pe.com.arka.notifications.model.notification.NotificationChannel;

@Getter
@Setter
@ConfigurationProperties(prefix = "notifications")
public class NotificationProperties {
    private String lowStockRecipient = "+51999999999";
    private NotificationChannel lowStockChannel = NotificationChannel.SMS;
}
