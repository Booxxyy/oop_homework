package ru.csu.iit.master2026.oot.hw02legacy;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import java.time.Clock;
import java.time.ZonedDateTime;

// 6 задание
/**
 * Расширение JUnit: разрешает параметр Clock в тестовых методах
 * Берёт значение из аннотации @FixedClock (с метода или с класса)
 */
public class FixedClockExtension implements ParameterResolver {

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return parameterContext.getParameter().getType() == Clock.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        String value = getFixedClockValue(extensionContext);
        if (value == null) {
            throw new IllegalStateException(
                    "Аннотация @FixedClock не найдена на методе или классе теста " +
                            extensionContext.getDisplayName());
        }
        ZonedDateTime zdt = ZonedDateTime.parse(value);
        return Clock.fixed(zdt.toInstant(), zdt.getZone());
    }

    private String getFixedClockValue(ExtensionContext context) {
        // Сначала ищем на методе
        FixedClock methodAnnotation = context.getTestMethod()
                .map(m -> m.getAnnotation(FixedClock.class))
                .orElse(null);
        if (methodAnnotation != null) {
            return methodAnnotation.value();
        }
        // Затем на классе
        return context.getTestClass()
                .map(c -> c.getAnnotation(FixedClock.class))
                .map(FixedClock::value)
                .orElse(null);
    }
}