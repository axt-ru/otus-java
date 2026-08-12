package ru.otus.atm;

import java.util.*;

public class AtmImpl implements Atm {

    private final String name;
    private final Map<Banknote, Cell> cells = new EnumMap<>(Banknote.class);
    private final AtmState initialState;

    public AtmImpl(String name, List<Banknote> initialBanknotes) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя банкомата обязательно");
        }
        this.name = name;
        for (Banknote banknote : Banknote.values()) {
            cells.put(banknote, new Cell(banknote));
        }
        deposit(initialBanknotes);
        this.initialState = saveState();   // снимок при установке
    }

    private AtmState saveState() {
        Map<Banknote, Integer> snapshot = new EnumMap<>(Banknote.class);
        cells.forEach((banknote, cell) -> snapshot.put(banknote, cell.getCount()));
        return new AtmState(snapshot);
    }

    @Override
    public void restoreInitialState() {
        initialState.banknotes().forEach((banknote, count) -> cells.get(banknote).setCount(count));
    }

    @Override
    public void deposit(List<Banknote> banknotes) {
        if (banknotes == null) {
            throw new IllegalArgumentException("Список банкнот не может быть null");
        }
        for (Banknote banknote : banknotes) {
            if (banknote == null) {
                throw new IllegalArgumentException("Банкнота не может быть null");
            }
            cells.get(banknote).put(1);
        }
    }

    @Override
    public List<Banknote> withdraw(int sum) {
        if (sum <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной: " + sum);
        }
        Map<Banknote, Integer> plan = new EnumMap<>(Banknote.class);
        int remaining = sum;
        List<Banknote> fromLargest = Arrays.stream(Banknote.values())
                .sorted(Comparator.comparingInt(Banknote::getValue).reversed())
                .toList();

        for (Banknote banknote : fromLargest) {
            int taken = Math.min(remaining / banknote.getValue(), cells.get(banknote).getCount());
            if (taken > 0) {
                plan.put(banknote, taken);
                remaining -= taken * banknote.getValue();
            }
        }
        if (remaining != 0) {
            throw new NotEnoughMoneyException("Невозможно выдать %d в банкомате %s".formatted(sum, name));
        }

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
        return cells.values().stream().mapToInt(Cell::getTotalSum).sum();
    }

    @Override
    public String getName() {
        return name;
    }
}