package com.developerprashant.notificationrouter.notification.router;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.dto.NotificationResponse;
import com.developerprashant.notificationrouter.entity.*;
import com.developerprashant.notificationrouter.notification.provider.NotificationProvider;
import com.developerprashant.notificationrouter.service.NotificationHistoryService;
import com.developerprashant.notificationrouter.service.UserPreferenceService;
import com.developerprashant.notificationrouter.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationRouterImplTest {

    @Mock
    private UserService userService;

    @Mock
    private UserPreferenceService userPreferenceService;

    @Mock
    private NotificationHistoryService notificationHistoryService;

    @Mock
    private NotificationProvider emailProvider;

    @Mock
    private NotificationProvider smsProvider;

    @Mock
    private NotificationProvider pushProvider;

    @Mock
    private NotificationProvider inAppProvider;

    private NotificationRouterImpl notificationRouter;

    private User testUser;

    @BeforeEach
    void setUp() {
        // Setup provider mocks to return their respective channels
        lenient().when(emailProvider.getChannel()).thenReturn(NotificationChannel.EMAIL);
        lenient().when(smsProvider.getChannel()).thenReturn(NotificationChannel.SMS);
        lenient().when(pushProvider.getChannel()).thenReturn(NotificationChannel.PUSH);
        lenient().when(inAppProvider.getChannel()).thenReturn(NotificationChannel.IN_APP);

        List<NotificationProvider> providers = Arrays.asList(emailProvider, smsProvider, pushProvider, inAppProvider);

        notificationRouter = new NotificationRouterImpl(
                providers,
                userService,
                userPreferenceService,
                notificationHistoryService
        );

        testUser = User.builder()
                .id("1")
                .name("John Doe")
                .email("john@example.com")
                .phoneNumber("+919876543210")
                .deviceToken("token_1")
                .build();
    }

    @Test
    void shouldRouteToAllProvidersWhenAllChannelsAreEnabled() throws Exception {
        // Arrange
        NotificationRequest request = NotificationRequest.builder()
                .userId("1")
                .title("Hello")
                .body("Welcome home")
                .channels(Arrays.asList(NotificationChannel.EMAIL, NotificationChannel.SMS, NotificationChannel.PUSH, NotificationChannel.IN_APP))
                .build();

        UserPreference preference = UserPreference.builder()
                .userId("1")
                .emailEnabled(true)
                .smsEnabled(true)
                .pushEnabled(true)
                .inAppEnabled(true)
                .build();

        when(userService.getUserById("1")).thenReturn(Optional.of(testUser));
        when(userPreferenceService.getPreferenceByUserId("1")).thenReturn(Optional.of(preference));

        // Act
        NotificationResponse response = notificationRouter.route(request);

        // Assert
        assertNotNull(response);
        assertEquals(4, response.getSuccessfulChannels().size());
        assertTrue(response.getSuccessfulChannels().containsAll(Arrays.asList(NotificationChannel.EMAIL, NotificationChannel.SMS, NotificationChannel.PUSH, NotificationChannel.IN_APP)));
        assertTrue(response.getFailedChannels().isEmpty());
        assertTrue(response.getSkippedChannels().isEmpty());

        verify(emailProvider, times(1)).send(eq(testUser), eq(request));
        verify(smsProvider, times(1)).send(eq(testUser), eq(request));
        verify(pushProvider, times(1)).send(eq(testUser), eq(request));
        verify(inAppProvider, times(1)).send(eq(testUser), eq(request));

        verify(notificationHistoryService, times(4)).saveHistory(
                eq("1"), eq("Hello"), eq("Welcome home"), any(NotificationChannel.class), eq(NotificationStatus.SUCCESS), any()
        );
    }

    @Test
    void shouldSkipSmsWhenUserHasOptedOut() throws Exception {
        // Arrange
        NotificationRequest request = NotificationRequest.builder()
                .userId("1")
                .title("Hello")
                .body("Welcome home")
                .channels(Arrays.asList(NotificationChannel.EMAIL, NotificationChannel.SMS, NotificationChannel.PUSH))
                .build();

        UserPreference preference = UserPreference.builder()
                .userId("1")
                .emailEnabled(true)
                .smsEnabled(false) // SMS Opt-out
                .pushEnabled(true)
                .inAppEnabled(true)
                .build();

        when(userService.getUserById("1")).thenReturn(Optional.of(testUser));
        when(userPreferenceService.getPreferenceByUserId("1")).thenReturn(Optional.of(preference));

        // Act
        NotificationResponse response = notificationRouter.route(request);

        // Assert
        assertNotNull(response);
        assertEquals(2, response.getSuccessfulChannels().size());
        assertTrue(response.getSuccessfulChannels().contains(NotificationChannel.EMAIL));
        assertTrue(response.getSuccessfulChannels().contains(NotificationChannel.PUSH));
        
        assertEquals(1, response.getSkippedChannels().size());
        assertTrue(response.getSkippedChannels().contains(NotificationChannel.SMS));
        
        assertTrue(response.getFailedChannels().isEmpty());

        verify(emailProvider, times(1)).send(eq(testUser), eq(request));
        verify(pushProvider, times(1)).send(eq(testUser), eq(request));
        verify(smsProvider, never()).send(any(), any());

        verify(notificationHistoryService, times(1)).saveHistory(
                eq("1"), eq("Hello"), eq("Welcome home"), eq(NotificationChannel.EMAIL), eq(NotificationStatus.SUCCESS), any()
        );
        verify(notificationHistoryService, times(1)).saveHistory(
                eq("1"), eq("Hello"), eq("Welcome home"), eq(NotificationChannel.PUSH), eq(NotificationStatus.SUCCESS), any()
        );
        verify(notificationHistoryService, times(1)).saveHistory(
                eq("1"), eq("Hello"), eq("Welcome home"), eq(NotificationChannel.SMS), eq(NotificationStatus.SKIPPED), any()
        );
    }

    @Test
    void shouldSkipAllProvidersWhenAllChannelsAreDisabled() {
        // Arrange
        NotificationRequest request = NotificationRequest.builder()
                .userId("1")
                .title("Hello")
                .body("Welcome home")
                .channels(Arrays.asList(NotificationChannel.EMAIL, NotificationChannel.SMS, NotificationChannel.PUSH, NotificationChannel.IN_APP))
                .build();

        UserPreference preference = UserPreference.builder()
                .userId("1")
                .emailEnabled(false)
                .smsEnabled(false)
                .pushEnabled(false)
                .inAppEnabled(false)
                .build();

        when(userService.getUserById("1")).thenReturn(Optional.of(testUser));
        when(userPreferenceService.getPreferenceByUserId("1")).thenReturn(Optional.of(preference));

        // Act
        NotificationResponse response = notificationRouter.route(request);

        // Assert
        assertNotNull(response);
        assertTrue(response.getSuccessfulChannels().isEmpty());
        assertTrue(response.getFailedChannels().isEmpty());
        assertEquals(4, response.getSkippedChannels().size());

        verifyNoInteractions(emailProvider, smsProvider, pushProvider, inAppProvider);

        verify(notificationHistoryService, times(4)).saveHistory(
                eq("1"), eq("Hello"), eq("Welcome home"), any(NotificationChannel.class), eq(NotificationStatus.SKIPPED), any()
        );
    }

    @Test
    void shouldContinueRoutingWhenOneProviderFails() throws Exception {
        // Arrange
        NotificationRequest request = NotificationRequest.builder()
                .userId("1")
                .title("Fail test")
                .body("Welcome home")
                .channels(Arrays.asList(NotificationChannel.EMAIL, NotificationChannel.SMS))
                .build();

        UserPreference preference = UserPreference.builder()
                .userId("1")
                .emailEnabled(true)
                .smsEnabled(true)
                .build();

        when(userService.getUserById("1")).thenReturn(Optional.of(testUser));
        when(userPreferenceService.getPreferenceByUserId("1")).thenReturn(Optional.of(preference));

        // Mock email provider to fail
        doThrow(new RuntimeException("Email service down")).when(emailProvider).send(any(), any());

        // Act
        NotificationResponse response = notificationRouter.route(request);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.getSuccessfulChannels().size());
        assertTrue(response.getSuccessfulChannels().contains(NotificationChannel.SMS));

        assertEquals(1, response.getFailedChannels().size());
        assertTrue(response.getFailedChannels().contains(NotificationChannel.EMAIL));

        verify(emailProvider, times(1)).send(eq(testUser), eq(request));
        verify(smsProvider, times(1)).send(eq(testUser), eq(request));

        verify(notificationHistoryService, times(1)).saveHistory(
                eq("1"), eq("Fail test"), eq("Welcome home"), eq(NotificationChannel.EMAIL), eq(NotificationStatus.FAILED), eq("Email service down")
        );
        verify(notificationHistoryService, times(1)).saveHistory(
                eq("1"), eq("Fail test"), eq("Welcome home"), eq(NotificationChannel.SMS), eq(NotificationStatus.SUCCESS), any()
        );
    }
}
