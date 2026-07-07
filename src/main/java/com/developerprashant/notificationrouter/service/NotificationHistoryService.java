package com.developerprashant.notificationrouter.service;

import com.developerprashant.notificationrouter.entity.NotificationChannel;
import com.developerprashant.notificationrouter.entity.NotificationHistory;
import com.developerprashant.notificationrouter.entity.NotificationStatus;

/**
 * Service interface for logging and auditing notification history.
 */
public interface NotificationHistoryService {

    /**
     * Persists a notification dispatch log.
     *
     * @param userId        the recipient user ID
     * @param title         the message title
     * @param body          the message body
     * @param channel       the channel used for delivery
     * @param status        the result status of the dispatch
     * @param failureReason the cause of failure, if applicable
     * @return the saved NotificationHistory entry
     */
    NotificationHistory saveHistory(String userId, String title, String body,
                                    NotificationChannel channel, NotificationStatus status,
                                    String failureReason);
}
