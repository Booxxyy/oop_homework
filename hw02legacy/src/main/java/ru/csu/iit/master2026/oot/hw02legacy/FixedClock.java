package ru.csu.iit.master2026.oot.hw02legacy;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// 6 задание
/**
 * Аннотация для теста: параметр Clock получает остановленные часы с указанным моментом
 * Формат: ISO-8601, например "2026-12-10T10:00:00+05:00"
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface FixedClock {
    String value();
}