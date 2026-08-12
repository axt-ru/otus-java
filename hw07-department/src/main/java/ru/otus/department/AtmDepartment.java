package ru.otus.department;

import java.util.ArrayList;
import java.util.List;
import ru.otus.atm.AtmComponent;

public class AtmDepartment implements AtmComponent {

    private final String name;
    private final List<AtmComponent> components = new ArrayList<>();
    private final List<AtmEventListener> listeners = new ArrayList<>();

    public AtmDepartment(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя департамента обязательно");
        }
        this.name = name;
    }

    public void add(AtmComponent component) {
        if (component == null) {
            throw new IllegalArgumentException("Компонент не может быть null");
        }
        components.add(component);
        notifyListeners(new AtmEvent(name, "добавлен " + component.getName(), component.getBalance()));
    }

    public void addListener(AtmEventListener listener) {
        listeners.add(listener);
    }

    public void removeListener(AtmEventListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners(AtmEvent event) {
        listeners.forEach(listener -> listener.onEvent(event));
    }

    @Override
    public int getBalance() {
        int total = components.stream().mapToInt(AtmComponent::getBalance).sum();
        notifyListeners(new AtmEvent(name, "запрошен общий остаток", total));
        return total;
    }

    @Override
    public void restoreInitialState() {
        components.forEach(AtmComponent::restoreInitialState);
        notifyListeners(new AtmEvent(name, "состояние восстановлено", getBalanceQuietly()));
    }

    private int getBalanceQuietly() {
        return components.stream().mapToInt(AtmComponent::getBalance).sum();
    }

    @Override
    public String getName() {
        return name;
    }
}