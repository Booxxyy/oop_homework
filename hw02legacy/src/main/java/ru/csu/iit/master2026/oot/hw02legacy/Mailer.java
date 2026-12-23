package ru.csu.iit.master2026.oot.hw02legacy;

// 6 задание
/** Порт для отправки писем */
public interface Mailer {
    void send(String to, String text);
}