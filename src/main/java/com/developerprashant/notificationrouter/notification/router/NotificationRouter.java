package com.developerprashant.notificationrouter.notification.router;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.dto.NotificationResponse;

/**
 * Interface mapping the central logic of notification routing.
 */
public interface NotificationRouter {

    /**
     * Central routing method that dispatches notifications across requested channels
     * while checking and respecting user opt-in preferences.
     *
     * @param request the notification payload request
     * @return the routing response summary DTO
     */
    NotificationResponse route(NotificationRequest request);
}
