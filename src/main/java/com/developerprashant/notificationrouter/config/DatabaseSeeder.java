package com.developerprashant.notificationrouter.config;

import com.developerprashant.notificationrouter.entity.User;
import com.developerprashant.notificationrouter.entity.UserPreference;
import com.developerprashant.notificationrouter.repository.UserPreferenceRepository;
import com.developerprashant.notificationrouter.repository.UserRepository;
import com.developerprashant.notificationrouter.util.NotificationConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Startup component to seed sample User and UserPreference records into MongoDB.
 */
@Slf4j
@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserPreferenceRepository userPreferenceRepository;

    /**
     * Constructor injection for repositories.
     *
     * @param userRepository            the User repository
     * @param userPreferenceRepository the UserPreference repository
     */
    public DatabaseSeeder(UserRepository userRepository, UserPreferenceRepository userPreferenceRepository) {
        this.userRepository = userRepository;
        this.userPreferenceRepository = userPreferenceRepository;
    }

    @Override
    public void run(String... args) {
        log.info("Checking database state for seeding...");

        // Clear existing data to maintain clean testing/run baseline
        userRepository.deleteAll();
        userPreferenceRepository.deleteAll();

        log.info("Seeding test users and preferences into MongoDB...");

        // 1. User 1: Email enabled, SMS disabled, Push enabled, In-App enabled
        User user1 = User.builder()
                .id(NotificationConstants.SEED_USER_1_ID)
                .name(NotificationConstants.SEED_USER_1_NAME)
                .email("john@example.com")
                .phoneNumber("+919876543210")
                .deviceToken("token_user_1")
                .build();
        UserPreference pref1 = UserPreference.builder()
                .userId(NotificationConstants.SEED_USER_1_ID)
                .emailEnabled(true)
                .smsEnabled(false)
                .pushEnabled(true)
                .inAppEnabled(true)
                .build();

        // 2. User 2: All enabled
        User user2 = User.builder()
                .id(NotificationConstants.SEED_USER_2_ID)
                .name(NotificationConstants.SEED_USER_2_NAME)
                .email("jane@example.com")
                .phoneNumber("+918765432109")
                .deviceToken("token_user_2")
                .build();
        UserPreference pref2 = UserPreference.builder()
                .userId(NotificationConstants.SEED_USER_2_ID)
                .emailEnabled(true)
                .smsEnabled(true)
                .pushEnabled(true)
                .inAppEnabled(true)
                .build();

        // 3. User 3: Only Email enabled
        User user3 = User.builder()
                .id(NotificationConstants.SEED_USER_3_ID)
                .name(NotificationConstants.SEED_USER_3_NAME)
                .email("bob@example.com")
                .phoneNumber("+917654321098")
                .deviceToken("token_user_3")
                .build();
        UserPreference pref3 = UserPreference.builder()
                .userId(NotificationConstants.SEED_USER_3_ID)
                .emailEnabled(true)
                .smsEnabled(false)
                .pushEnabled(false)
                .inAppEnabled(false)
                .build();

        // Save collections
        userRepository.saveAll(List.of(user1, user2, user3));
        userPreferenceRepository.saveAll(List.of(pref1, pref2, pref3));

        log.info("Successfully seeded 3 users and their opt-in preference configurations.");
    }
}
