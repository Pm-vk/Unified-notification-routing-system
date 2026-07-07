package com.developerprashant.notificationrouter.notification.provider;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.entity.NotificationChannel;
import com.developerprashant.notificationrouter.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Provider implementation for In-App notification channel.
 */
@Slf4j
@Component
public class InAppNotificationProvider implements NotificationProvider {

    @Override
    public void send(User user, NotificationRequest request) throws Exception {
        log.info("Creating In-App Notification for user ID: {}", user.getId());
        // Simulation of actual sending logic
        if (user.getId() == null || user.getId().isBlank()) {
            throw new IllegalArgumentException("User ID is missing");
        }
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.IN_APP;
    }
}
