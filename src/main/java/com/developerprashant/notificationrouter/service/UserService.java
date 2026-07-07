package com.developerprashant.notificationrouter.service;

import com.developerprashant.notificationrouter.entity.User;
import java.util.Optional;

/**
 * Service interface for User entity operations.
 */
public interface UserService {
    
    /**
     * Retrieves a user by their unique identifier.
     *
     * @param id the user ID
     * @return an optional containing the User if found
     */
    Optional<User> getUserById(String id);
    
    /**
     * Saves a user to the database.
     *
     * @param user the user entity to save
     * @return the saved user entity
     */
    User saveUser(User user);
}
