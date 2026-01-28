package org.example.shortlink.service;

import org.example.shortlink.model.User;
import org.example.shortlink.repository.UserRepository;

import java.util.UUID;

public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UUID generateUserId() {
        return UUID.randomUUID();
    }

    public User getOrCreateUser(UUID userId) {
        return userRepository.getOrCreateUser(userId);
    }

    public User findUser(UUID userId) {
        return userRepository.findById(userId);
    }
}