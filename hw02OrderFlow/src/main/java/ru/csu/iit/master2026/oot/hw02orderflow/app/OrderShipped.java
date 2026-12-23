package ru.csu.iit.master2026.oot.hw02orderflow.app;

import ru.csu.iit.master2026.oot.hw02orderflow.domain.Order;

// 5 задание, часть Б2
/** Событие: заказ передан в доставку */
public record OrderShipped(Order order) implements OrderEvent {
}