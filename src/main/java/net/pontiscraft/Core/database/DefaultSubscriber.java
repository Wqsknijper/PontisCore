package net.pontiscraft.Core.database;

import lombok.Getter;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class DefaultSubscriber<T> implements Subscriber<T> {

    private final Consumer<T> onNext;
    private final Consumer<Throwable> onError;
    private final Runnable onComplete;
    private Subscription subscription;
    @Getter
    private final List<T> items = new ArrayList<>();

    public DefaultSubscriber(Consumer<T> onNext, Consumer<Throwable> onError, Runnable onComplete) {
        this.onNext = onNext;
        this.onError = onError;
        this.onComplete = onComplete;
    }

    @Override
    public void onSubscribe(Subscription s) {
        this.subscription = s;
        s.request(Long.MAX_VALUE);
        System.out.println("Subscription started");
    }

    @Override
    public void onNext(T t) {
        items.add(t);
        if (onNext != null) {
            onNext.accept(t);
        }
        System.out.println("Received item: " + t);
    }

    @Override
    public void onError(Throwable t) {
        if (onError != null) {
            onError.accept(t);
        }
        System.err.println("Error occurred: " + t.getMessage());
    }

    @Override
    public void onComplete() {
        if (onComplete != null) {
            onComplete.run();
        }
        System.out.println("Subscription completed");
    }
}
