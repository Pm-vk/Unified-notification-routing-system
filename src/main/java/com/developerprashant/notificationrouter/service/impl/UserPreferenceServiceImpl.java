package com.developerprashant.notificationrouter.service.impl;

import com.developerprashant.notificationrouter.entity.UserPreference;
import com.developerprashant.notificationrouter.repository.UserPreferenceRepository;
import com.developerprashant.notificationrouter.service.UserPreferenceService;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Service implementation for managing User Preferences.
 */
@Service
public class UserPreferenceServiceImpl implements UserPreferenceService {

    private final UserPreferenceRepository userPreferenceRepository;

    /**
     * Constructor injection for UserPreferenceRepository.
     *
     * @param userPreferenceRepository the UserPreference repository
     */
    public UserPreferenceServiceImpl(UserPreferenceRepository userPreferenceRepository) {
        this.userPreferenceRepository = userPreferenceRepository;
    }

    @Override
    public Optional<UserPreference> getPreferenceByUserId(String userId) {
        return userPreferenceRepository.findByUserId(userId);
    }

    @Override
    public UserPreference savePreference(UserPreference preference) {
        return userPreferenceRepository.save(preference);
    }
}
