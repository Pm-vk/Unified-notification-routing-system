package com.developerprashant.notificationrouter.notification.provider;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.entity.NotificationChannel;
import com.developerprashant.notificationrouter.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InAppNotificationProviderTest {

    private InAppNotificationProvider provider;
    private NotificationRequest testRequest;

    @BeforeEach
    void setUp() {
        provider = new InAppNotificationProvider();
        testRequest = NotificationRequest.builder()
                .userId("user_1")
                .title("In-App Notification")
                .body("Hello in app!")
                .channels(List.of(NotificationChannel.IN_APP))
                .build();
    }

    @Test
    void shouldExecuteSuccessfullyWhenUserIdIsPresent() {
        // Arrange
        User user = User.builder()
                .id("user_1")
                .build();

        // Act & Assert
        assertDoesNotThrow(() -> provider.send(user, testRequest));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenUserIdIsMissing() {
        // Arrange
        User user = User.builder()
                .id("") // Missing ID
                .build();

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> provider.send(user, testRequest)
        );
        assertEquals("User ID is missing", exception.getMessage());
    }

    @Test
    void shouldReturnCorrectChannel() {
        assertEquals(NotificationChannel.IN_APP, provider.getChannel());
    }
}
