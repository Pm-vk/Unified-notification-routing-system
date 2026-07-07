package com.developerprashant.notificationrouter.service;

import com.developerprashant.notificationrouter.entity.UserPreference;
import com.developerprashant.notificationrouter.repository.UserPreferenceRepository;
import com.developerprashant.notificationrouter.service.impl.UserPreferenceServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserPreferenceServiceTest {

    @Mock
    private UserPreferenceRepository userPreferenceRepository;

    @InjectMocks
    private UserPreferenceServiceImpl userPreferenceService;

    @Test
    void shouldReturnPreferencesForExistingUser() {
        // Arrange
        UserPreference preference = UserPreference.builder()
                .userId("user_1")
                .emailEnabled(true)
                .smsEnabled(false)
                .build();

        when(userPreferenceRepository.findByUserId("user_1")).thenReturn(Optional.of(preference));

        // Act
        Optional<UserPreference> result = userPreferenceService.getPreferenceByUserId("user_1");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("user_1", result.get().getUserId());
        assertTrue(result.get().isEmailEnabled());
        assertFalse(result.get().isSmsEnabled());
        verify(userPreferenceRepository, times(1)).findByUserId("user_1");
    }

    @Test
    void shouldReturnEmptyWhenPreferencesAreMissing() {
        // Arrange
        when(userPreferenceRepository.findByUserId("user_2")).thenReturn(Optional.empty());

        // Act
        Optional<UserPreference> result = userPreferenceService.getPreferenceByUserId("user_2");

        // Assert
        assertTrue(result.isEmpty());
        verify(userPreferenceRepository, times(1)).findByUserId("user_2");
    }

    @Test
    void shouldSaveUserPreferencesSuccessfully() {
        // Arrange
        UserPreference preference = UserPreference.builder()
                .userId("user_3")
                .emailEnabled(true)
                .smsEnabled(true)
                .build();

        when(userPreferenceRepository.save(any(UserPreference.class))).thenReturn(preference);

        // Act
        UserPreference saved = userPreferenceService.savePreference(preference);

        // Assert
        assertNotNull(saved);
        assertEquals("user_3", saved.getUserId());
        assertTrue(saved.isEmailEnabled());
        assertTrue(saved.isSmsEnabled());
        verify(userPreferenceRepository, times(1)).save(preference);
    }
}
