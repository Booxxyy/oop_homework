package ru.csu.iit.master2026.oot.hw01orderflow.app;

import ru.csu.iit.master2026.oot.hw01orderflow.domain.Money;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.Order;
import ru.csu.iit.master2026.oot.hw01orderflow.domain.OrderId;

import java.util.List;
import java.util.Optional;

public abstract class SalesReport {

    public record Totals(int count, int express, Money revenue, Optional<OrderId> largest) {
    }

    private final OrderRepository orders;

    protected SalesReport(OrderRepository orders) {
        this.orders = orders;
    }

    public final String render() {
        StringBuilder out = new StringBuilder();
        header(out);
        List<Order> all = orders.findAll();

        // 2.счетчик для отфильтрованных заказов
        int count = 0;
        int express = 0;
        Money revenue = Money.ZERO;

        // 2.ищем крупнейший только отфильтрованных
        Order largestOrder = null;

        for (Order order : all) {
            if (!include(order)) continue;

            count++; // 2.считаем только отфильтрованные

            // 2. было instanceof ExpressDelivery замена на вызов метода
            if (order.delivery().isExpress()) {
                express++;
            }
            if (order.status().paid()) {
                revenue = revenue.plus(order.total());
            }

            // 2. ищем крупнейший среди отфильтрованных
            if (largestOrder == null || order.total().compareTo(largestOrder.total()) > 0) {
                largestOrder = order;
            }
            row(out, order);
        }

        // 2. теперь передаем колво count а не all size
        Optional<OrderId> largest = Optional.ofNullable(largestOrder).map(Order::id);
        footer(out, new Totals(count, express, revenue, largest));
        return out.toString();
    }

    // 2. хук-метод, по умолчанию включаем все заказы
    protected boolean include(Order order) {
        return true;
    }

    protected void header(StringBuilder out) {
    }

    protected abstract void row(StringBuilder out, Order order);

    protected abstract void footer(StringBuilder out, Totals totals);
}