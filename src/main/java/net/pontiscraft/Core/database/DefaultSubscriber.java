package net.pontiscraft.Core.database;

import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

import java.util.function.Consumer;

public class DefaultSubscriber<T> implements Subscriber<T> {

    private final int bufferSize;
    private Consumer<T> onNext;
    private Runnable onComplete;
    private Consumer<Throwable> onError;

    public DefaultSubscriber(int bufferSize) {
        this.bufferSize = bufferSize;
    }

    @Override
    public void onSubscribe(Subscription s) {
        s.request(bufferSize);
    }

    @Override
    public void onNext(T t) {
        if (onNext != null) {
            onNext.accept(t);
        }
    }

    @Override
    public void onError(Throwable t) {
        if (onError != null) {
            onError.accept(t);
        } else {
            t.printStackTrace();  // Print stacktrace if no custom error handler is provided
        }
    }

    @Override
    public void onComplete() {
        if (onComplete != null) {
            onComplete.run();
        }
    }

    public void executeOnNext(Consumer<T> onNext) {
        this.onNext = onNext;
    }

    public void executeOnComplete(Runnable onComplete) {
        this.onComplete = onComplete;
    }

    public void executeOnError(Consumer<Throwable> onError) {
        this.onError = onError;
    }
}
