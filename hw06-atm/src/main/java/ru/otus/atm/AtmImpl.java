package ru.otus.atm;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class AtmImpl implements Atm {

    private final Map<Banknote, Cell> cells = new EnumMap<>(Banknote.class);

    public AtmImpl() {
        for (Banknote banknote : Banknote.values()) {
            cells.put(banknote, new Cell(banknote));
        }
    }

    @Override
    public void deposit(List<Banknote> banknotes) {
        for (Banknote banknote : banknotes) {
            cells.get(banknote).put(1);
        }
    }

    @Override
    public List<Banknote> withdraw(int sum) {
        if (sum <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной: " + sum);
        }
        if (sum > getBalance()) {
            throw new NotEnoughMoneyException("В банкомате недостаточно средств для выдачи " + sum);
        }

        // Подбор купюр ничего не изымая
        Map<Banknote, Integer> plan = new EnumMap<>(Banknote.class);
        int remaining = sum;
        List<Banknote> fromLargest = Arrays.stream(Banknote.values())
                .sorted(Comparator.comparingInt(Banknote::getValue).reversed())
                .toList();

        for (Banknote banknote : fromLargest) {
            int needed = remaining / banknote.getValue();
            int available = cells.get(banknote).getCount();
            int taken = Math.min(needed, available);
            if (taken > 0) {
                plan.put(banknote, taken);
                remaining -= taken * banknote.getValue();
            }
        }

        if (remaining != 0) {
            throw new NotEnoughMoneyException("Невозможно выдать %d имеющимися номиналами".formatted(sum));
        }

        // изымаем из ячеек и отдаём
        List<Banknote> result = new ArrayList<>();
        plan.forEach((banknote, count) -> {
            cells.get(banknote).take(count);
            for (int i = 0; i < count; i++) {
                result.add(banknote);
            }
        });
        return result;
    }

    @Override
    public int getBalance() {
        return cells.values().stream()
                .mapToInt(Cell::getTotalSum)
                .sum();
    }
}