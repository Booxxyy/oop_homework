package ru.csu.iit.master2026.oot.hw02orderflow.app;

import ru.csu.iit.master2026.oot.hw02orderflow.domain.CustomerId;
import ru.csu.iit.master2026.oot.hw02orderflow.domain.Money;
import ru.csu.iit.master2026.oot.hw02orderflow.domain.Order;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


// 5 задание
/** Декоратор: не больше N уведомлений в час одному клиенту */
public final class ThrottlingNotifier implements Notifier {

    private final Notifier inner;
    private final Clock clock;
    private final int perHour;
    private final Map<CustomerId, List<Instant>> sentTimes = new HashMap<>();
    private int dropped = 0;

    public ThrottlingNotifier(Notifier inner, Clock clock, int perHour) {
        if (perHour < 1) {
            throw new IllegalArgumentException("perHour должен быть >= 1: " + perHour);
        }
        this.inner = inner;
        this.clock = clock;
        this.perHour = perHour;
    }

    @Override
    public void orderPlaced(Order order) {
        if (trySend(order)) {
            inner.orderPlaced(order);
        }
    }

    @Override
    public void orderPaid(Order order) {
        if (trySend(order)) {
            inner.orderPaid(order);
        }
    }

    @Override
    public void orderShipped(Order order) {
        if (trySend(order)) {
            inner.orderShipped(order);
        }
    }

    @Override
    public void orderCancelled(Order order, Money refund) {
        // orderCancelled передаётся всегда и тоже учитывается
        CustomerId customerId = order.customer().id();
        Instant now = clock.instant();
        recordSent(customerId, now);
        inner.orderCancelled(order, refund);
    }

    /** Сколько уведомлений пропало с момента создания */
    public int dropped() {
        return dropped;
    }

    private boolean trySend(Order order) {
        CustomerId customerId = order.customer().id();
        Instant now = clock.instant();
        if (isAllowed(customerId, now)) {
            recordSent(customerId, now);
            return true;
        }
        dropped++;
        return false;
    }

    private boolean isAllowed(CustomerId customerId, Instant now) {
        List<Instant> times = sentTimes.get(customerId);
        if (times == null) {
            return true;
        }
        Instant hourAgo = now.minusSeconds(3600);
        long count = times.stream().filter(t -> t.isAfter(hourAgo)).count();
        return count < perHour;
    }

    private void recordSent(CustomerId customerId, Instant time) {
        sentTimes.computeIfAbsent(customerId, k -> new ArrayList<>()).add(time);
    }
}