package pe.com.arka.notifications.config;

import lombok.extern.java.Log;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.com.arka.notifications.model.notification.NotificationLog;
import pe.com.arka.notifications.model.notification.gateways.NotificationSender;
import pe.com.arka.notifications.model.notification.gateways.NotificationSettingsGateway;
import reactor.core.publisher.Mono;

import java.util.logging.Level;

@Configuration
@EnableConfigurationProperties(NotificationProperties.class)
@Log
public class NotificationRuntimeConfig {

    @Bean
    public NotificationSettingsGateway notificationSettingsGateway(NotificationProperties properties) {
        return new NotificationSettingsGateway() {
            @Override
            public String lowStockRecipient() {
                return properties.getLowStockRecipient();
            }

            @Override
            public pe.com.arka.notifications.model.notification.NotificationChannel lowStockChannel() {
                return properties.getLowStockChannel();
            }
        };
    }

    @Bean
    public NotificationSender notificationSender() {
        return notificationLog -> Mono.fromSupplier(() -> {
            log.log(Level.INFO,
                    "Simulated notification sent: channel={0}, recipient={1}, subject={2}, eventType={3}",
                    new Object[]{
                            notificationLog.getChannel(),
                            notificationLog.getRecipient(),
                            notificationLog.getSubject(),
                            notificationLog.getEventType()
                    });
            return simulatedResponse(notificationLog);
        });
    }

    private String simulatedResponse(NotificationLog notificationLog) {
        return switch (notificationLog.getChannel()) {
            case SMS -> "SIMULATED_SMS_DELIVERY";
            case EMAIL -> "SIMULATED_EMAIL_DELIVERY";
        };
    }
}
