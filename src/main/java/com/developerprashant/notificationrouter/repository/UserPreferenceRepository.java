package com.developerprashant.notificationrouter.repository;

import com.developerprashant.notificationrouter.entity.UserPreference;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for UserPreference MongoDB documents.
 */
@Repository
public interface UserPreferenceRepository extends MongoRepository<UserPreference, String> {
    
    /**
     * Find preference configuration by user ID.
     *
     * @param userId the ID of the user
     * @return an optional containing the UserPreference if found
     */
    Optional<UserPreference> findByUserId(String userId);
}
