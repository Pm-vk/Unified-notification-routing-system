package com.developerprashant.notificationrouter.notification.provider;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.entity.NotificationChannel;
import com.developerprashant.notificationrouter.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmailNotificationProviderTest {

    private EmailNotificationProvider provider;
    private NotificationRequest testRequest;

    @BeforeEach
    void setUp() {
        provider = new EmailNotificationProvider();
        testRequest = NotificationRequest.builder()
                .userId("user_1")
                .title("Subject")
                .body("Message body")
                .channels(List.of(NotificationChannel.EMAIL))
                .build();
    }

    @Test
    void shouldExecuteSuccessfullyWhenEmailIsPresent() {
        // Arrange
        User user = User.builder()
                .id("user_1")
                .email("test@example.com")
                .build();

        // Act & Assert (Should complete without exception)
        assertDoesNotThrow(() -> provider.send(user, testRequest));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenEmailIsMissing() {
        // Arrange
        User user = User.builder()
                .id("user_1")
                .email("") // Blank email
                .build();

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> provider.send(user, testRequest)
        );
        assertEquals("User email address is missing", exception.getMessage());
    }

    @Test
    void shouldReturnCorrectChannel() {
        assertEquals(NotificationChannel.EMAIL, provider.getChannel());
    }
}
