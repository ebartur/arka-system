package pe.com.arka.notifications.model.notification.gateways;

import pe.com.arka.notifications.model.notification.NotificationChannel;

public interface NotificationSettingsGateway {

    String lowStockRecipient();

    NotificationChannel lowStockChannel();
}
