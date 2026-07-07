package com.developerprashant.notificationrouter.mapper;

import com.developerprashant.notificationrouter.dto.NotificationResponse;
import com.developerprashant.notificationrouter.entity.NotificationChannel;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Mapper utility class mapping notification entities and DTOs.
 */
@Component
public class NotificationMapper {

    /**
     * Map lists of channel routing statuses to a NotificationResponse.
     *
     * @param message           summary message
     * @param successfulChannels successful delivery channels
     * @param failedChannels     failed delivery channels
     * @param skippedChannels    skipped delivery channels
     * @return a NotificationResponse DTO
     */
    public NotificationResponse toResponse(String message,
                                           List<NotificationChannel> successfulChannels,
                                           List<NotificationChannel> failedChannels,
                                           List<NotificationChannel> skippedChannels) {
        return NotificationResponse.builder()
                .message(message)
                .successfulChannels(successfulChannels)
                .failedChannels(failedChannels)
                .skippedChannels(skippedChannels)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
