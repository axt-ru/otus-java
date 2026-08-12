package ru.otus.atm;

class Cell {
    private final Banknote banknote;
    private int count;

    Cell(Banknote banknote) {
        this.banknote = banknote;
    }

    void put(int amount) {
        count += amount;
    }

    void take(int amount) {
        if (amount > count) {
            throw new IllegalStateException("В ячейке %s нет %d банкнот".formatted(banknote, amount));
        }
        count -= amount;
    }

    int getCount() {
        return count;
    }

    int getTotalSum() {
        return banknote.getValue() * count;
    }
}