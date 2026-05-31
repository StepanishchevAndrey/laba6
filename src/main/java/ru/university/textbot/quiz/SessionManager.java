package ru.university.textbot.quiz;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    private final Map<Long, UserSession> sessions = new ConcurrentHashMap<>();

    public UserSession getSession(long userId, String userName) {
        return sessions.computeIfAbsent(userId, id -> new UserSession(id, userName));
    }

    public UserSession getSession(long userId) {
        return sessions.get(userId);
    }

    public void removeSession(long userId) {
        sessions.remove(userId);
    }

    public boolean hasSession(long userId) {
        return sessions.containsKey(userId);
    }
}