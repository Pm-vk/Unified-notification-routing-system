package com.developerprashant.notificationrouter.notification.router;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.dto.NotificationResponse;
import com.developerprashant.notificationrouter.entity.*;
import com.developerprashant.notificationrouter.exception.UserNotFoundException;
import com.developerprashant.notificationrouter.notification.provider.NotificationProvider;
import com.developerprashant.notificationrouter.service.NotificationHistoryService;
import com.developerprashant.notificationrouter.service.UserPreferenceService;
import com.developerprashant.notificationrouter.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service implementing central routing rules for outbound notifications.
 */
@Slf4j
@Service
public class NotificationRouterImpl implements NotificationRouter {

    private final Map<NotificationChannel, NotificationProvider> providers;
    private final UserService userService;
    private final UserPreferenceService userPreferenceService;
    private final NotificationHistoryService notificationHistoryService;

    /**
     * Constructor injection resolving all registered NotificationProviders.
     *
     * @param providerList               list of all NotificationProvider beans
     * @param userService                user profile service
     * @param userPreferenceService      user opt-in preference service
     * @param notificationHistoryService history audit service
     */
    public NotificationRouterImpl(
            List<NotificationProvider> providerList,
            UserService userService,
            UserPreferenceService userPreferenceService,
            NotificationHistoryService notificationHistoryService) {
        this.providers = providerList.stream()
                .collect(Collectors.toMap(NotificationProvider::getChannel, Function.identity()));
        this.userService = userService;
        this.userPreferenceService = userPreferenceService;
        this.notificationHistoryService = notificationHistoryService;
    }

    @Override
    public NotificationResponse route(NotificationRequest request) {
        log.info("Routing notification request for user ID: {}", request.getUserId());

        // 1. Fetch User (throw exception if not found)
        User user = userService.getUserById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + request.getUserId()));

        // 2. Fetch UserPreferences (fallback to all enabled if not found for safety)
        UserPreference preference = userPreferenceService.getPreferenceByUserId(request.getUserId())
                .orElseGet(() -> {
                    log.warn("Preferences not found for user ID: {}. Defaulting all channels to enabled.", request.getUserId());
                    return UserPreference.builder()
                            .userId(request.getUserId())
                            .emailEnabled(true)
                            .smsEnabled(true)
                            .pushEnabled(true)
                            .inAppEnabled(true)
                            .build();
                });

        List<NotificationChannel> successful = new ArrayList<>();
        List<NotificationChannel> failed = new ArrayList<>();
        List<NotificationChannel> skipped = new ArrayList<>();

        // 3. Process each requested channel
        for (NotificationChannel channel : request.getChannels()) {
            if (channel == null) {
                continue;
            }

            // Check Preference
            boolean isEnabled = preference.isChannelEnabled(channel);
            if (!isEnabled) {
                log.info("Channel {} is disabled for user ID: {}. Skipping dispatch.", channel, request.getUserId());
                skipped.add(channel);
                notificationHistoryService.saveHistory(
                        request.getUserId(),
                        request.getTitle(),
                        request.getBody(),
                        channel,
                        NotificationStatus.SKIPPED,
                        "Channel disabled in user preferences"
                );
                continue;
            }

            // Route to Provider
            NotificationProvider provider = providers.get(channel);
            if (provider == null) {
                log.error("No notification provider register for channel: {}", channel);
                failed.add(channel);
                notificationHistoryService.saveHistory(
                        request.getUserId(),
                        request.getTitle(),
                        request.getBody(),
                        channel,
                        NotificationStatus.FAILED,
                        "No provider found for channel: " + channel
                );
                continue;
            }

            try {
                provider.send(user, request);
                successful.add(channel);
                notificationHistoryService.saveHistory(
                        request.getUserId(),
                        request.getTitle(),
                        request.getBody(),
                        channel,
                        NotificationStatus.SUCCESS,
                        null
                );
            } catch (Exception e) {
                log.error("Failed to send notification via channel {} for user ID: {}. Error: {}", 
                        channel, request.getUserId(), e.getMessage());
                failed.add(channel);
                notificationHistoryService.saveHistory(
                        request.getUserId(),
                        request.getTitle(),
                        request.getBody(),
                        channel,
                        NotificationStatus.FAILED,
                        e.getMessage()
                );
            }
        }

        String summaryMessage = String.format(
                "Notification routing process completed. Successful: %s, Failed: %s, Skipped: %s",
                successful, failed, skipped
        );

        return NotificationResponse.builder()
                .message(summaryMessage)
                .successfulChannels(successful)
                .failedChannels(failed)
                .skippedChannels(skipped)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
