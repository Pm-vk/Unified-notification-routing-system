package com.developerprashant.notificationrouter.notification.provider;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.entity.NotificationChannel;
import com.developerprashant.notificationrouter.entity.User;

/**
 * Strategy interface for executing notification dispatch over a specific channel.
 */
public interface NotificationProvider {

    /**
     * Dispatch the notification request to the user.
     *
     * @param user    the recipient user entity
     * @param request the notification payload
     * @throws Exception if sending fails
     */
    void send(User user, NotificationRequest request) throws Exception;

    /**
     * Get the channel supported by this provider.
     *
     * @return the NotificationChannel enum value
     */
    NotificationChannel getChannel();
}
