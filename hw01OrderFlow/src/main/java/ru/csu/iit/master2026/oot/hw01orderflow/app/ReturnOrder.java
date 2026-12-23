package ru.csu.iit.master2026.oot.hw01orderflow.app;

import ru.csu.iit.master2026.oot.hw01orderflow.domain.Money;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.Order;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.OrderId;

// 2. сценарий возврата заказа (аналог CancelOrder)
public final class ReturnOrder {
    private final OrderRepository orders;
    private final Notifier notifier;

    public ReturnOrder(OrderRepository orders, Notifier notifier) {
        this.orders = orders;
        this.notifier = notifier;
    }

    // 2. метод возврат находит заказ, меняет статус, сохраняет, уведомляет
    public void returnOrder(OrderId id) {
        Order order = orders.find(id)
                .orElseThrow(() -> new IllegalArgumentException("Заказ не найден: " + id));

        order.returnOrder();
        orders.save(order);

        // 2. используем существующий orderCancelled — возврат = отмена с возвратом денег
        Money refund = order.total();
        notifier.orderCancelled(order, refund); // Используем существующее уведомление об отмене/возврате
    }
}