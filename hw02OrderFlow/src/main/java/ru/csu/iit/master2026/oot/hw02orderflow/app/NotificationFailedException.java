package ru.csu.iit.master2026.oot.hw02orderflow.app;

// задание 1
/**
 * Уведомление не доставлено, его можно повторить.
 * Лежит в app, потому что это часть контракта порта Notifier.
 */
public class NotificationFailedException extends RuntimeException {

    public NotificationFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}