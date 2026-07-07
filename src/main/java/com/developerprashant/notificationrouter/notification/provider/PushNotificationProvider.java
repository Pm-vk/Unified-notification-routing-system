package com.developerprashant.notificationrouter.notification.provider;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.entity.NotificationChannel;
import com.developerprashant.notificationrouter.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Provider implementation for Push notification channel.
 */
@Slf4j
@Component
public class PushNotificationProvider implements NotificationProvider {

    @Override
    public void send(User user, NotificationRequest request) throws Exception {
        log.info("Sending Push Notification to device token: {}", user.getDeviceToken());
        // Simulation of actual sending logic
        if (user.getDeviceToken() == null || user.getDeviceToken().isBlank()) {
            throw new IllegalArgumentException("User device token is missing");
        }
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.PUSH;
    }
}
