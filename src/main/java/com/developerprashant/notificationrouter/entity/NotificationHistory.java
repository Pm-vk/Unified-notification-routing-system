package com.developerprashant.notificationrouter.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Historical dispatch log stored in MongoDB.
 */
@Document(collection = "notification_histories")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationHistory {
    @Id
    private String id;
    private String userId;
    private String title;
    private String body;
    private NotificationChannel channel;
    private NotificationStatus status;
    private String failureReason;
    private LocalDateTime timestamp;
}
