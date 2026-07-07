package com.developerprashant.notificationrouter.repository;

import com.developerprashant.notificationrouter.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for User MongoDB documents.
 */
@Repository
public interface UserRepository extends MongoRepository<User, String> {
}
