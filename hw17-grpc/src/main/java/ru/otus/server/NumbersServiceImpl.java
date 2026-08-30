package ru.otus.server;

import io.grpc.stub.StreamObserver;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.otus.protobuf.NumberRequest;
import ru.otus.protobuf.NumberResponse;
import ru.otus.protobuf.RemoteNumbersServiceGrpc;

public class NumbersServiceImpl extends RemoteNumbersServiceGrpc.RemoteNumbersServiceImplBase {
    private static final Logger log = LoggerFactory.getLogger(NumbersServiceImpl.class);

    private static final int DELAY_SECONDS = 2;

    @Override
    public void generateNumbers(NumberRequest request, StreamObserver<NumberResponse> responseObserver) {
        log.info("получен запрос: firstValue:{}, lastValue:{}", request.getFirstValue(), request.getLastValue());
        try {
            for (var value = request.getFirstValue() + 1; value <= request.getLastValue(); value++) {
                responseObserver.onNext(
                        NumberResponse.newBuilder().setValue(value).build());
                log.info("отправлено значение:{}", value);
                TimeUnit.SECONDS.sleep(DELAY_SECONDS);
            }
            responseObserver.onCompleted();
            log.info("последовательность отправлена полностью");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(e);
        }
    }
}
