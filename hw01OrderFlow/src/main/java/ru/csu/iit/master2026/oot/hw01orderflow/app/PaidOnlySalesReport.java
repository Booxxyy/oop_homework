package ru.csu.iit.master2026.oot.hw01orderflow.app;

import ru.csu.iit.master2026.oot.hw01orderflow.domain.Order;

// 2. отчет только по оплаченным заказам мой вар а6
public final class PaidOnlySalesReport extends SalesReport {

    public PaidOnlySalesReport(OrderRepository orders) {
        super(orders);
    }

    // хук включаем только оплаченные
    @Override
    protected boolean include(Order order) {
        return order.status().paid();
    }

    // формат строки
    @Override
    protected void row(StringBuilder out, Order order) {
        out.append("%-6s %-9s %s\n".formatted(order.id(), order.status(), order.total()));
    }

    // формат итогов "Опл заказаов" вместо обычных "заказов"
    @Override
    protected void footer(StringBuilder out, Totals totals) {
        out.append("Оплаченных заказов: ").append(totals.count())
                .append(", выручка: ").append(totals.revenue())
                .append(", крупнейший: ").append(totals.largest().map(Object::toString).orElse("—"));
    }
}