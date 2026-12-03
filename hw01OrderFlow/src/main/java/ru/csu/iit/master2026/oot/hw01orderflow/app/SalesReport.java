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
        int count = 0;
        int express = 0;
        Money revenue = Money.ZERO;
        Order largestOrder = null;

        for (Order order : all) {
            if (!include(order)) continue;

            count++;
            if (order.delivery().isExpress()) {
                express++;
            }
            if (order.status().paid()) {
                revenue = revenue.plus(order.total());
            }
            if (largestOrder == null || order.total().compareTo(largestOrder.total()) > 0) {
                largestOrder = order;
            }
            row(out, order);
        }

        Optional<OrderId> largest = Optional.ofNullable(largestOrder).map(Order::id);
        footer(out, new Totals(count, express, revenue, largest));
        return out.toString();
    }

    protected boolean include(Order order) {
        return true;
    }

    protected void header(StringBuilder out) {
    }

    protected abstract void row(StringBuilder out, Order order);

    protected abstract void footer(StringBuilder out, Totals totals);
}