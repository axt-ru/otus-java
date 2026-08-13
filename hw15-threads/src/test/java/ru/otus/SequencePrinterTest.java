package ru.otus;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SequencePrinterTest {

    private static final int MAX_VALUE = 10;

    @Test
    @DisplayName("Потоки печатают по очереди, первым всегда начинает поток 1")
    void threadsPrintByTurns() throws InterruptedException {
        var stepsPerThread = 20;
        List<String> lines = Collections.synchronizedList(new ArrayList<>());
        var printer = new SequencePrinter(MAX_VALUE, stepsPerThread, lines::add);

        var executor = Executors.newFixedThreadPool(2);
        executor.submit(() -> printer.print(SequencePrinter.SECOND_THREAD));
        executor.submit(() -> printer.print(SequencePrinter.FIRST_THREAD));
        executor.shutdown();
        assertThat(executor.awaitTermination(30, TimeUnit.SECONDS)).isTrue();

        assertThat(lines).hasSize(stepsPerThread * 2);
        assertThat(lines.get(0)).startsWith("Поток 1:");

        for (var idx = 0; idx < lines.size(); idx++) {
            var expectedThread = idx % 2 == 0 ? 1 : 2;
            assertThat(lines.get(idx)).startsWith("Поток %d:".formatted(expectedThread));
        }
    }

    @Test
    @DisplayName("Значения идут от 1 до 10 и обратно")
    void valuesGoUpAndDown() throws InterruptedException {
        var stepsPerThread = 20;
        List<String> lines = Collections.synchronizedList(new ArrayList<>());
        var printer = new SequencePrinter(MAX_VALUE, stepsPerThread, lines::add);

        var executor = Executors.newFixedThreadPool(2);
        executor.submit(() -> printer.print(SequencePrinter.FIRST_THREAD));
        executor.submit(() -> printer.print(SequencePrinter.SECOND_THREAD));
        executor.shutdown();
        assertThat(executor.awaitTermination(30, TimeUnit.SECONDS)).isTrue();

        var firstThreadValues = lines.stream()
                .filter(line -> line.startsWith("Поток 1:"))
                .map(line -> Integer.parseInt(line.substring(line.indexOf(':') + 1).trim()))
                .toList();

        assertThat(firstThreadValues)
                .startsWith(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 2);
    }
}
