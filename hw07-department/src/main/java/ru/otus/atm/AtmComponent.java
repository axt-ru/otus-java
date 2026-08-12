package ru.otus.atm;

public interface AtmComponent {
    String getName();

    int getBalance();

    void restoreInitialState();
}