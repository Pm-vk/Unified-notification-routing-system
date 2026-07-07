package com.developerprashant.notificationrouter.repository;

import com.developerprashant.notificationrouter.entity.NotificationHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for NotificationHistory MongoDB documents.
 */
@Repository
public interface NotificationHistoryRepository extends MongoRepository<NotificationHistory, String> {
}
