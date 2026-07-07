package com.developerprashant.notificationrouter.dto;

import com.developerprashant.notificationrouter.entity.NotificationChannel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Incoming DTO payload representing a unified notification dispatch request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest {

    @NotBlank(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Message title is required")
    private String title;

    @NotBlank(message = "Message body is required")
    private String body;

    @NotEmpty(message = "At least one target notification channel must be specified")
    private List<NotificationChannel> channels;
}
