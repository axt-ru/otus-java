package ru.otus.auth;

import java.util.Map;

public class InMemoryUserAuthService implements UserAuthService {

    private final Map<String, String> users;

    public InMemoryUserAuthService(Map<String, String> users) {
        if (users == null || users.isEmpty()) {
            throw new IllegalArgumentException("Список пользователей не может быть пустым");
        }
        this.users = Map.copyOf(users);
    }

    @Override
    public boolean authenticate(String login, String password) {
        if (login == null || password == null) {
            return false;
        }
        return password.equals(users.get(login));
    }
}
