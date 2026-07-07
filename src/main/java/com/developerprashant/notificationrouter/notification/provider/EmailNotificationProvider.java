package com.developerprashant.notificationrouter.notification.provider;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.entity.NotificationChannel;
import com.developerprashant.notificationrouter.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Provider implementation for Email notification channel.
 */
@Slf4j
@Component
public class EmailNotificationProvider implements NotificationProvider {

    @Override
    public void send(User user, NotificationRequest request) throws Exception {
        log.info("Sending Email to {}", user.getEmail());
        // Simulation of actual sending logic
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("User email address is missing");
        }
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.EMAIL;
    }
}
