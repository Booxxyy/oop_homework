package ru.csu.iit.master2026.oot.hw02orderflow.app;

// 3 задание
/** Порт для публикации событий заказа */
public interface OrderEvents {

    void publish(OrderEvent event);
}