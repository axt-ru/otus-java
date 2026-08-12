package ru.otus.department;

import java.util.List;
import ru.otus.atm.*;

public class Demo {
    public static void main(String[] args) {
        Atm atm1 = new AtmImpl("ATM-1", List.of(
                Banknote.FIVE_THOUSAND, Banknote.THOUSAND, Banknote.FIVE_HUNDRED, Banknote.HUNDRED));
        Atm atm2 = new AtmImpl("ATM-2", List.of(
                Banknote.THOUSAND, Banknote.THOUSAND, Banknote.FIFTY));
        Atm atm3 = new AtmImpl("ATM-3", List.of(Banknote.FIVE_HUNDRED, Banknote.HUNDRED));

        AtmDepartment branch = new AtmDepartment("Филиал");
        AtmDepartment central = new AtmDepartment("Центральный департамент");
        central.addListener(new ConsoleEventListener());

        central.add(atm1);
        central.add(atm2);
        branch.add(atm3);
        central.add(branch);

        System.out.println("Общий остаток: " + central.getBalance());

        System.out.println("ATM-1 выдал: " + atm1.withdraw(1600));
        System.out.println("Остаток после выдачи: " + central.getBalance());

        central.restoreInitialState();
        System.out.println("Остаток после восстановления: " + central.getBalance());
    }
}