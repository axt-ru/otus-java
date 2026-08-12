package ru.otus.atm;

import java.util.Map;

public record AtmState(Map<Banknote, Integer> banknotes) {

    public AtmState {
        banknotes = Map.copyOf(banknotes);
    }
}