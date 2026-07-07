package com.developerprashant.notificationrouter.service;

import com.developerprashant.notificationrouter.entity.UserPreference;
import java.util.Optional;

/**
 * Service interface for UserPreference entity operations.
 */
public interface UserPreferenceService {

    /**
     * Retrieves preferences associated with a user ID.
     *
     * @param userId the user ID
     * @return an optional containing the UserPreference if found
     */
    Optional<UserPreference> getPreferenceByUserId(String userId);

    /**
     * Saves user preferences to the database.
     *
     * @param preference the UserPreference entity to save
     * @return the saved UserPreference entity
     */
    UserPreference savePreference(UserPreference preference);
}
