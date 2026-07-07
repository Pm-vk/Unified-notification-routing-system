package com.developerprashant.notificationrouter.notification.provider;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.entity.NotificationChannel;
import com.developerprashant.notificationrouter.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PushNotificationProviderTest {

    private PushNotificationProvider provider;
    private NotificationRequest testRequest;

    @BeforeEach
    void setUp() {
        provider = new PushNotificationProvider();
        testRequest = NotificationRequest.builder()
                .userId("user_1")
                .title("Push Title")
                .body("Push body content")
                .channels(List.of(NotificationChannel.PUSH))
                .build();
    }

    @Test
    void shouldExecuteSuccessfullyWhenDeviceTokenIsPresent() {
        // Arrange
        User user = User.builder()
                .id("user_1")
                .deviceToken("sample_token")
                .build();

        // Act & Assert
        assertDoesNotThrow(() -> provider.send(user, testRequest));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenDeviceTokenIsMissing() {
        // Arrange
        User user = User.builder()
                .id("user_1")
                .deviceToken(null) // Missing token
                .build();

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> provider.send(user, testRequest)
        );
        assertEquals("User device token is missing", exception.getMessage());
    }

    @Test
    void shouldReturnCorrectChannel() {
        assertEquals(NotificationChannel.PUSH, provider.getChannel());
    }
}
