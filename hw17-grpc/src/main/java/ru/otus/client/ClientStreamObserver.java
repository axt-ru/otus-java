package ru.otus.client;

import io.grpc.stub.StreamObserver;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.otus.protobuf.NumberResponse;

public class ClientStreamObserver implements StreamObserver<NumberResponse> {
    private static final Logger log = LoggerFactory.getLogger(ClientStreamObserver.class);

    private final AtomicInteger lastValueFromServer;

    public ClientStreamObserver(AtomicInteger lastValueFromServer) {
        this.lastValueFromServer = lastValueFromServer;
    }

    @Override
    public void onNext(NumberResponse numberResponse) {
        log.info("new value:{}", numberResponse.getValue());
        lastValueFromServer.set(numberResponse.getValue());
    }

    @Override
    public void onError(Throwable throwable) {
        log.error("ошибка при получении данных от сервера", throwable);
    }

    @Override
    public void onCompleted() {
        log.info("request completed");
    }
}
