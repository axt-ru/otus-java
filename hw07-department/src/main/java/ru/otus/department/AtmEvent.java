package ru.otus.department;

public record AtmEvent(String source, String action, int amount) {

    @Override
    public String toString() {
        return "[событие] %s: %s (%d)".formatted(source, action, amount);
    }
}