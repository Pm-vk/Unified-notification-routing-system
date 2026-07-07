package com.developerprashant.notificationrouter.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * User channel opt-in preferences stored in MongoDB.
 */
@Document(collection = "user_preferences")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPreference {
    @Id
    private String id;
    private String userId;
    private boolean emailEnabled;
    private boolean smsEnabled;
    private boolean pushEnabled;
    private boolean inAppEnabled;

    /**
     * Checks if a specific channel is enabled under this preference.
     *
     * @param channel the notification channel to check
     * @return true if enabled, false otherwise
     */
    public boolean isChannelEnabled(NotificationChannel channel) {
        if (channel == null) {
            return false;
        }
        return switch (channel) {
            case EMAIL -> emailEnabled;
            case SMS -> smsEnabled;
            case PUSH -> pushEnabled;
            case IN_APP -> inAppEnabled;
        };
    }
}
