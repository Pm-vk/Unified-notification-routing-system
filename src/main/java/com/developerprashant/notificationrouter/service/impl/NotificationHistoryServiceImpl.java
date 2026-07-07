package com.developerprashant.notificationrouter.service.impl;

import com.developerprashant.notificationrouter.entity.NotificationChannel;
import com.developerprashant.notificationrouter.entity.NotificationHistory;
import com.developerprashant.notificationrouter.entity.NotificationStatus;
import com.developerprashant.notificationrouter.repository.NotificationHistoryRepository;
import com.developerprashant.notificationrouter.service.NotificationHistoryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service implementation for managing and saving notification histories.
 */
@Service
public class NotificationHistoryServiceImpl implements NotificationHistoryService {

    private final NotificationHistoryRepository repository;

    /**
     * Constructor injection for NotificationHistoryRepository.
     *
     * @param repository the NotificationHistory repository
     */
    public NotificationHistoryServiceImpl(NotificationHistoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public NotificationHistory saveHistory(String userId, String title, String body,
                                           NotificationChannel channel, NotificationStatus status,
                                           String failureReason) {
        NotificationHistory history = NotificationHistory.builder()
                .userId(userId)
                .title(title)
                .body(body)
                .channel(channel)
                .status(status)
                .failureReason(failureReason)
                .timestamp(LocalDateTime.now())
                .build();
        return repository.save(history);
    }
}
