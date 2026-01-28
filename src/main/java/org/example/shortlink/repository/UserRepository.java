package org.example.shortlink.repository;

import org.example.shortlink.model.User;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class UserRepository {
    private Map<UUID, User> users = new HashMap<>();

    public User getOrCreateUser(UUID userId) {
        return users.computeIfAbsent(userId, User::new);
    }

    public User findById(UUID userId) {
        return users.get(userId);
    }
}