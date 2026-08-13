package ru.otus;

import java.util.function.Consumer;

public class SequencePrinter {

    public static final int FIRST_THREAD = 1;
    public static final int SECOND_THREAD = 2;

    private static final int MIN_VALUE = 1;

    private final int maxValue;
    private final int stepsPerThread;
    private final Consumer<String> output;

    private final Object monitor = new Object();
    private int activeThread = FIRST_THREAD;

    public SequencePrinter(int maxValue, int stepsPerThread, Consumer<String> output) {
        if (maxValue <= MIN_VALUE) {
            throw new IllegalArgumentException("Максимальное значение должно быть больше " + MIN_VALUE);
        }
        if (stepsPerThread <= 0) {
            throw new IllegalArgumentException("Количество шагов должно быть положительным");
        }
        if (output == null) {
            throw new IllegalArgumentException("Приёмник вывода обязателен");
        }
        this.maxValue = maxValue;
        this.stepsPerThread = stepsPerThread;
        this.output = output;
    }

    public void print(int threadNumber) {
        var value = MIN_VALUE;
        var step = 1;

        for (var printed = 0; printed < stepsPerThread; printed++) {
            synchronized (monitor) {
                while (activeThread != threadNumber) {
                    try {
                        monitor.wait();
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }

                output.accept("Поток %d: %d".formatted(threadNumber, value));

                if (value == maxValue) {
                    step = -1;
                } else if (value == MIN_VALUE) {
                    step = 1;
                }
                value += step;

                activeThread = threadNumber == FIRST_THREAD ? SECOND_THREAD : FIRST_THREAD;
                monitor.notifyAll();
            }
        }
    }
}
