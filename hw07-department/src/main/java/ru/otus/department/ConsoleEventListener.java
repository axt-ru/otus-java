package ru.otus.department;

public class ConsoleEventListener implements AtmEventListener {

    @Override
    public void onEvent(AtmEvent event) {
        System.out.println(event);
    }
}