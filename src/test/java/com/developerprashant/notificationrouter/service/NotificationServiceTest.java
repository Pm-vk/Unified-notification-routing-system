package com.developerprashant.notificationrouter.service;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.dto.NotificationResponse;
import com.developerprashant.notificationrouter.entity.*;
import com.developerprashant.notificationrouter.exception.UserNotFoundException;
import com.developerprashant.notificationrouter.notification.provider.NotificationProvider;
import com.developerprashant.notificationrouter.notification.router.NotificationRouter;
import com.developerprashant.notificationrouter.notification.router.NotificationRouterImpl;
import com.developerprashant.notificationrouter.repository.NotificationHistoryRepository;
import com.developerprashant.notificationrouter.repository.UserPreferenceRepository;
import com.developerprashant.notificationrouter.repository.UserRepository;
import com.developerprashant.notificationrouter.service.impl.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserPreferenceRepository userPreferenceRepository;

    @Mock
    private NotificationHistoryRepository notificationHistoryRepository;

    @Mock
    private NotificationProvider emailProvider;

    private NotificationService notificationService;

    private User testUser;
    private UserPreference userPreference;

    @BeforeEach
    void setUp() {
        lenient().when(emailProvider.getChannel()).thenReturn(NotificationChannel.EMAIL);

        UserService userService = new UserServiceImpl(userRepository);
        UserPreferenceService userPreferenceService = new UserPreferenceServiceImpl(userPreferenceRepository);
        NotificationHistoryService notificationHistoryService = new NotificationHistoryServiceImpl(notificationHistoryRepository);

        NotificationRouter notificationRouter = new NotificationRouterImpl(
                List.of(emailProvider),
                userService,
                userPreferenceService,
                notificationHistoryService
        );

        notificationService = new NotificationServiceImpl(notificationRouter);

        testUser = User.builder()
                .id("user_123")
                .name("Alice")
                .email("alice@example.com")
                .build();

        userPreference = UserPreference.builder()
                .userId("user_123")
                .emailEnabled(true)
                .build();
    }

    @Test
    void shouldSuccessfullyProcessNotification() throws Exception {
        // Arrange
        NotificationRequest request = NotificationRequest.builder()
                .userId("user_123")
                .title("Alert")
                .body("Hello!")
                .channels(List.of(NotificationChannel.EMAIL))
                .build();

        when(userRepository.findById("user_123")).thenReturn(Optional.of(testUser));
        when(userPreferenceRepository.findByUserId("user_123")).thenReturn(Optional.of(userPreference));

        // Act
        NotificationResponse response = notificationService.sendNotification(request);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.getSuccessfulChannels().size());
        assertTrue(response.getSuccessfulChannels().contains(NotificationChannel.EMAIL));
        assertTrue(response.getFailedChannels().isEmpty());
        assertTrue(response.getSkippedChannels().isEmpty());

        verify(emailProvider, times(1)).send(eq(testUser), eq(request));
        verify(notificationHistoryRepository, times(1)).save(any(NotificationHistory.class));
    }

    @Test
    void shouldThrowUserNotFoundExceptionWhenUserDoesNotExist() {
        // Arrange
        NotificationRequest request = NotificationRequest.builder()
                .userId("unknown_user")
                .title("Alert")
                .body("Hello!")
                .channels(List.of(NotificationChannel.EMAIL))
                .build();

        // Mock UserRepository to return empty Optional
        when(userRepository.findById("unknown_user")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> notificationService.sendNotification(request));
        verifyNoInteractions(emailProvider);
        verifyNoInteractions(notificationHistoryRepository);
    }

    @Test
    void shouldPassCorrectChannelsToRouter() throws Exception {
        // Arrange
        NotificationRequest request = NotificationRequest.builder()
                .userId("user_123")
                .title("Alert")
                .body("Hello!")
                .channels(List.of(NotificationChannel.EMAIL))
                .build();

        when(userRepository.findById("user_123")).thenReturn(Optional.of(testUser));
        when(userPreferenceRepository.findByUserId("user_123")).thenReturn(Optional.of(userPreference));

        // Act
        NotificationResponse response = notificationService.sendNotification(request);

        // Assert
        assertNotNull(response);
        assertEquals(request.getChannels(), response.getSuccessfulChannels());
    }
}
