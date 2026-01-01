package com.example.websocketchat.service;
import com.example.websocketchat.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserService {
    // In-memory user storage (replace with database)
    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Set<String> onlineUsers = ConcurrentHashMap.newKeySet();

    public void addUser(User user) {
        users.put(user.getId(), user);
        log.info("Added user: {}", user.getUsername());
    }

    public void setUserOnline(String userId) {
        onlineUsers.add(userId);
        log.info("User {} is now online", userId);
    }

    public void setUserOffline(String userId) {
        onlineUsers.remove(userId);
        log.info("User {} is now offline", userId);
    }

    public List<User> searchUsers(String query) {
        return users.values().stream()
                .filter(user -> user.getUsername().toLowerCase().contains(query.toLowerCase())
                        || user.getId().toLowerCase().contains(query.toLowerCase()))
                .limit(10)
                .collect(Collectors.toList());
    }

    public List<User> getOnlineUsers() {
        return users.values().stream()
                .filter(user -> onlineUsers.contains(user.getId()))
                .collect(Collectors.toList());
    }

    public Optional<User> getUser(String userId) {
        return Optional.ofNullable(users.get(userId));
    }

    public boolean isUserOnline(String userId) {
        return onlineUsers.contains(userId);
    }
}
