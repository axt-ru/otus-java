package ru.otus.atm;

class Cell {
    private final Banknote banknote;
    private int count;

    Cell(Banknote banknote) {
        this.banknote = banknote;
    }

    void put(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Количество должно быть положительным: " + amount);
        }
        count += amount;
    }

    void take(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Количество должно быть положительным: " + amount);
        }
        if (amount > count) {
            throw new IllegalStateException("В ячейке %s нет %d банкнот".formatted(banknote, amount));
        }
        count -= amount;
    }

    void setCount(int newCount) {
        if (newCount < 0) {
            throw new IllegalArgumentException("Количество не может быть отрицательным: " + newCount);
        }
        this.count = newCount;
    }

    int getCount() {
        return count;
    }

    int getTotalSum() {
        return banknote.getValue() * count;
    }
}