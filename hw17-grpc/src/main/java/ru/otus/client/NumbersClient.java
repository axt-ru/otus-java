package ru.otus.client;

import io.grpc.ManagedChannelBuilder;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.otus.protobuf.NumberRequest;
import ru.otus.protobuf.RemoteNumbersServiceGrpc;

public class NumbersClient {
    private static final Logger log = LoggerFactory.getLogger(NumbersClient.class);

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8190;
    private static final int FIRST_VALUE = 0;
    private static final int LAST_VALUE = 30;
    private static final int ITERATIONS = 50;

    public static void main(String[] args) throws InterruptedException {
        log.info("numbers Client is starting...");

        var channel = ManagedChannelBuilder.forAddress(SERVER_HOST, SERVER_PORT)
                .usePlaintext()
                .build();
        var stub = RemoteNumbersServiceGrpc.newStub(channel);
        var lastValueFromServer = new AtomicInteger(0);

        var request = NumberRequest.newBuilder()
                .setFirstValue(FIRST_VALUE)
                .setLastValue(LAST_VALUE)
                .build();
        stub.generateNumbers(request, new ClientStreamObserver(lastValueFromServer));

        var currentValue = 0;
        for (var iteration = 0; iteration < ITERATIONS; iteration++) {
            currentValue = currentValue + lastValueFromServer.getAndSet(0) + 1;
            log.info("currentValue:{}", currentValue);
            TimeUnit.SECONDS.sleep(1);
        }

        channel.shutdownNow();
        channel.awaitTermination(5, TimeUnit.SECONDS);
        log.info("numbers Client is stopped");
    }
}
