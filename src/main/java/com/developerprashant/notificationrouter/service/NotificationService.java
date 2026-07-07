package com.developerprashant.notificationrouter.service;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.dto.NotificationResponse;

/**
 * High-level orchestration service interface for notifications.
 */
public interface NotificationService {

    /**
     * Dispatch the notification request.
     *
     * @param request the notification payload
     * @return the routing response details
     */
    NotificationResponse sendNotification(NotificationRequest request);
}
