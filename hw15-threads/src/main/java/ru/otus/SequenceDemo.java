package ru.otus;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SequenceDemo {

    private static final Logger log = LoggerFactory.getLogger(SequenceDemo.class);

    private static final int MAX_VALUE = 10;
    private static final int STEPS_PER_THREAD = 20;

    public static void main(String[] args) throws InterruptedException {
        var printer = new SequencePrinter(MAX_VALUE, STEPS_PER_THREAD, log::info);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        executor.submit(() -> printer.print(SequencePrinter.FIRST_THREAD));
        executor.submit(() -> printer.print(SequencePrinter.SECOND_THREAD));

        executor.shutdown();
        if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
            executor.shutdownNow();
        }
        log.info("готово");
    }
}
