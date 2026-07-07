package com.developerprashant.notificationrouter.notification.provider;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.entity.NotificationChannel;
import com.developerprashant.notificationrouter.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Provider implementation for SMS notification channel.
 */
@Slf4j
@Component
public class SmsNotificationProvider implements NotificationProvider {

    @Override
    public void send(User user, NotificationRequest request) throws Exception {
        log.info("Sending SMS to {}", user.getPhoneNumber());
        // Simulation of actual sending logic
        if (user.getPhoneNumber() == null || user.getPhoneNumber().isBlank()) {
            throw new IllegalArgumentException("User phone number is missing");
        }
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.SMS;
    }
}
