package com.developerprashant.notificationrouter.service;

import com.developerprashant.notificationrouter.entity.NotificationChannel;
import com.developerprashant.notificationrouter.entity.NotificationHistory;
import com.developerprashant.notificationrouter.entity.NotificationStatus;
import com.developerprashant.notificationrouter.repository.NotificationHistoryRepository;
import com.developerprashant.notificationrouter.service.impl.NotificationHistoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationHistoryServiceTest {

    @Mock
    private NotificationHistoryRepository repository;

    @InjectMocks
    private NotificationHistoryServiceImpl historyService;

    @Test
    void shouldSaveHistoryWithSuccessStatus() {
        // Arrange
        ArgumentCaptor<NotificationHistory> captor = ArgumentCaptor.forClass(NotificationHistory.class);
        when(repository.save(any(NotificationHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        NotificationHistory history = historyService.saveHistory(
                "user_1", "Test Title", "Test Body", NotificationChannel.EMAIL, NotificationStatus.SUCCESS, null
        );

        // Assert
        assertNotNull(history);
        assertEquals("user_1", history.getUserId());
        assertEquals("Test Title", history.getTitle());
        assertEquals("Test Body", history.getBody());
        assertEquals(NotificationChannel.EMAIL, history.getChannel());
        assertEquals(NotificationStatus.SUCCESS, history.getStatus());
        assertNull(history.getFailureReason());
        assertNotNull(history.getTimestamp());

        verify(repository, times(1)).save(captor.capture());
        assertEquals(NotificationStatus.SUCCESS, captor.getValue().getStatus());
        assertNull(captor.getValue().getFailureReason());
    }

    @Test
    void shouldSaveHistoryWithFailedStatusAndReason() {
        // Arrange
        ArgumentCaptor<NotificationHistory> captor = ArgumentCaptor.forClass(NotificationHistory.class);
        when(repository.save(any(NotificationHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        NotificationHistory history = historyService.saveHistory(
                "user_1", "Test Title", "Test Body", NotificationChannel.SMS, NotificationStatus.FAILED, "Carrier connection timeout"
        );

        // Assert
        assertNotNull(history);
        assertEquals("user_1", history.getUserId());
        assertEquals(NotificationChannel.SMS, history.getChannel());
        assertEquals(NotificationStatus.FAILED, history.getStatus());
        assertEquals("Carrier connection timeout", history.getFailureReason());

        verify(repository, times(1)).save(captor.capture());
        assertEquals(NotificationStatus.FAILED, captor.getValue().getStatus());
        assertEquals("Carrier connection timeout", captor.getValue().getFailureReason());
    }

    @Test
    void shouldSaveHistoryWithSkippedStatus() {
        // Arrange
        ArgumentCaptor<NotificationHistory> captor = ArgumentCaptor.forClass(NotificationHistory.class);
        when(repository.save(any(NotificationHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        NotificationHistory history = historyService.saveHistory(
                "user_1", "Test Title", "Test Body", NotificationChannel.PUSH, NotificationStatus.SKIPPED, "User opted-out"
        );

        // Assert
        assertNotNull(history);
        assertEquals("user_1", history.getUserId());
        assertEquals(NotificationChannel.PUSH, history.getChannel());
        assertEquals(NotificationStatus.SKIPPED, history.getStatus());
        assertEquals("User opted-out", history.getFailureReason());

        verify(repository, times(1)).save(captor.capture());
        assertEquals(NotificationStatus.SKIPPED, captor.getValue().getStatus());
        assertEquals("User opted-out", captor.getValue().getFailureReason());
    }
}
