package net.pontiscraft.Core.database;

import lombok.Getter;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

import java.util.function.Consumer;

public class DefaultSubscriber<T> implements Subscriber<T> {

    @Getter
    private final long maxResults;

    public DefaultSubscriber(long maxResults) {
        this.maxResults = maxResults;
    }

    private Runnable onCompleteRunnable = null;

    public void executeOnComplete(Runnable runnable) {
        this.onCompleteRunnable = runnable;
    }

    private Consumer<Object> onNextConsumer = null;

    public void executeOnNext(Consumer<Object> consumer) {
        this.onNextConsumer = consumer;
    }

    private Consumer<Throwable> onErrorConsumer = null;

    public void executeOnError(Consumer<Throwable> consumer) {
        this.onErrorConsumer = consumer;
    }

    @Override
    public void onNext(Object o) {
        if (onNextConsumer != null)
            onNextConsumer.accept(o);
    }

    @Override
    public void onSubscribe(Subscription subscription) {
        subscription.request(maxResults);
    }

    @Override
    public void onError(Throwable throwable) {
        if (onErrorConsumer != null)
            onErrorConsumer.accept(throwable);

        throwable.printStackTrace();
    }

    @Override
    public void onComplete() {
        if (onCompleteRunnable != null)
            onCompleteRunnable.run();
    }
}