package com.developerprashant.notificationrouter.notification.provider;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.entity.NotificationChannel;
import com.developerprashant.notificationrouter.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SmsNotificationProviderTest {

    private SmsNotificationProvider provider;
    private NotificationRequest testRequest;

    @BeforeEach
    void setUp() {
        provider = new SmsNotificationProvider();
        testRequest = NotificationRequest.builder()
                .userId("user_1")
                .title("SMS Title")
                .body("SMS message content")
                .channels(List.of(NotificationChannel.SMS))
                .build();
    }

    @Test
    void shouldExecuteSuccessfullyWhenPhoneNumberIsPresent() {
        // Arrange
        User user = User.builder()
                .id("user_1")
                .phoneNumber("+919876543210")
                .build();

        // Act & Assert
        assertDoesNotThrow(() -> provider.send(user, testRequest));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenPhoneNumberIsMissing() {
        // Arrange
        User user = User.builder()
                .id("user_1")
                .phoneNumber("") // Blank phone
                .build();

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> provider.send(user, testRequest)
        );
        assertEquals("User phone number is missing", exception.getMessage());
    }

    @Test
    void shouldReturnCorrectChannel() {
        assertEquals(NotificationChannel.SMS, provider.getChannel());
    }
}
