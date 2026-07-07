package com.developerprashant.notificationrouter.controller;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.dto.NotificationResponse;
import com.developerprashant.notificationrouter.service.NotificationService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for submitting and routing notification payloads.
 */
@Slf4j
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Constructor injection for NotificationService.
     *
     * @param notificationService the notification service
     */
    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Accepts a notification payload, validates it, and triggers routing rules.
     *
     * @param request the validated request payload DTO
     * @return 200 OK with routing summary response DTO
     */
    @PostMapping
    public ResponseEntity<NotificationResponse> sendNotification(@Valid @RequestBody NotificationRequest request) {
        log.info("Received notification request for user ID: {}", request.getUserId());
        NotificationResponse response = notificationService.sendNotification(request);
        return ResponseEntity.ok(response);
    }
}
