package com.developerprashant.notificationrouter.exception;

/**
 * Exception thrown when a user ID cannot be found in the database.
 */
public class UserNotFoundException extends RuntimeException {
    
    public UserNotFoundException(String message) {
        super(message);
    }
}
