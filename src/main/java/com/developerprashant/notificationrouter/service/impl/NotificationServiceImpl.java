package com.developerprashant.notificationrouter.service.impl;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.dto.NotificationResponse;
import com.developerprashant.notificationrouter.notification.router.NotificationRouter;
import com.developerprashant.notificationrouter.service.NotificationService;
import org.springframework.stereotype.Service;

/**
 * High-level service orchestrating notification dispatches through the router.
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRouter notificationRouter;

    /**
     * Constructor injection for NotificationRouter.
     *
     * @param notificationRouter the notification router
     */
    public NotificationServiceImpl(NotificationRouter notificationRouter) {
        this.notificationRouter = notificationRouter;
    }

    @Override
    public NotificationResponse sendNotification(NotificationRequest request) {
        return notificationRouter.route(request);
    }
}
