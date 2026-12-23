package ru.csu.iit.master2026.oot.hw02orderflow.app;

import ru.csu.iit.master2026.oot.hw02orderflow.domain.Money;
import ru.csu.iit.master2026.oot.hw02orderflow.domain.Order;

// задание 1
/**
 * Декоратор повтора при сбое.
 *
 * Если inner бросил NotificationFailedException, вызов повторяется,
 * всего не больше maxAttempts попыток. После последней неудачи исключение пробрасывается.
 * Остальные исключения пробрасываются сразу, без повтора.
 */
public final class RetryingNotifier implements Notifier {

    private final Notifier inner;
    private final int maxAttempts;

    public RetryingNotifier(Notifier inner, int maxAttempts) {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts должен быть >= 1: " + maxAttempts);
        }
        this.inner = inner;
        this.maxAttempts = maxAttempts;
    }

    @Override
    public void orderPlaced(Order order) {
        retry(() -> inner.orderPlaced(order));
    }

    @Override
    public void orderPaid(Order order) {
        retry(() -> inner.orderPaid(order));
    }

    @Override
    public void orderShipped(Order order) {
        retry(() -> inner.orderShipped(order));
    }

    @Override
    public void orderCancelled(Order order, Money refund) {
        retry(() -> inner.orderCancelled(order, refund));
    }

    private void retry(Runnable action) {
        NotificationFailedException lastException = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                action.run();
                return;
            } catch (NotificationFailedException e) {
                lastException = e;
                if (attempt == maxAttempts) {
                    break;
                }
            }
        }

        throw lastException;
    }
}