package ru.otus.atm;

import java.util.List;

public interface Atm extends AtmComponent {
    void deposit(List<Banknote> banknotes);

    List<Banknote> withdraw(int sum);
}