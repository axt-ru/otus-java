package ru.otus.atm;

import java.util.List;

public class Demo {
    public static void main(String[] args) {
        Atm atm = new AtmImpl();

        atm.deposit(List.of(
                Banknote.FIVE_THOUSAND, Banknote.THOUSAND, Banknote.THOUSAND,
                Banknote.FIVE_HUNDRED, Banknote.HUNDRED, Banknote.HUNDRED, Banknote.FIFTY));

        System.out.println("Баланс: " + atm.getBalance());

        System.out.println("Выдано 1650: " + atm.withdraw(1650));
        System.out.println("Баланс после выдачи: " + atm.getBalance());

        try {
            atm.withdraw(30);
        } catch (NotEnoughMoneyException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        try {
            atm.withdraw(1_000_000);
        } catch (NotEnoughMoneyException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("Баланс не изменился: " + atm.getBalance());
    }
}