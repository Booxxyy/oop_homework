package ru.csu.iit.master2026.oot.hw02orderflow.app;

import ru.csu.iit.master2026.oot.hw02orderflow.domain.Order;

// 3 задание
/** Общий интерфейс событий заказа */
public interface OrderEvent {

    Order order();
}