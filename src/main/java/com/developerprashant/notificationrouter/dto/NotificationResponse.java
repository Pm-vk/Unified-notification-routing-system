package com.developerprashant.notificationrouter.dto;

import com.developerprashant.notificationrouter.entity.NotificationChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Outgoing DTO payload summarizing notification routing status and outcomes.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private String message;
    private List<NotificationChannel> successfulChannels;
    private List<NotificationChannel> failedChannels;
    private List<NotificationChannel> skippedChannels;
    private LocalDateTime timestamp;
}
