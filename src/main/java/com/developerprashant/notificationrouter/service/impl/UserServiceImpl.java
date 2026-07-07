package com.developerprashant.notificationrouter.service.impl;

import com.developerprashant.notificationrouter.entity.User;
import com.developerprashant.notificationrouter.repository.UserRepository;
import com.developerprashant.notificationrouter.service.UserService;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Service implementation for managing Users.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    /**
     * Constructor injection for UserRepository.
     *
     * @param userRepository the User repository
     */
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }

    @Override
    public User saveUser(User user) {
        return userRepository.save(user);
    }
}
