package ru.csu.iit.master2026.oot.hw02di;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.*;

/**
 * Свой маленький Spring: контейнер, который читает классы конфигурации с методами {@link Bean}.
 *
 * <ul>
 *   <li>объект каждого класса конфигурации создаётся конструктором без параметров;</li>
 *   <li>бин — результат метода с {@link Bean}; имя бина — имя метода; тип — объявленный тип результата;</li>
 *   <li>зависимости бина — параметры метода, контейнер находит их по типу;</li>
 *   <li>бины создаются в конструкторе контекста, по одному экземпляру; с {@link Prototype} — новый
 *       объект на каждый {@link #getBean} и на каждое внедрение;</li>
 *   <li>бины типа {@link BeanPostProcessor} создаются первыми и получают каждый следующий бин;</li>
 *   <li>цикл зависимостей — {@link IllegalStateException} с путём из имён бинов: {@code a → b → a}.</li>
 * </ul>
 */
public final class MiniContext {

    private final Map<String, BeanDefinition> definitions = new LinkedHashMap<>();
    private final Map<String, Object> singletons = new LinkedHashMap<>();
    private final List<BeanPostProcessor> postProcessors = new ArrayList<>();
    private final Set<String> creating = new LinkedHashSet<>();

    public MiniContext(Class<?>... configs) {

        // 1. Создаем объекты конфигураций
        List<Object> configInstances = new ArrayList<>();
        for (Class<?> configClass : configs) {
            try {
                configInstances.add(configClass.getDeclaredConstructor().newInstance());
            } catch (Exception e) {
                throw new IllegalStateException("Не удалось создать конфигурацию " + configClass.getName(), e);
            }
        }

        // 2. Сканируем методы @Bean
        for (Object config : configInstances) {
            for (Method method : config.getClass().getDeclaredMethods()) {
                if (method.isAnnotationPresent(Bean.class)) {
                    String name = method.getName();
                    boolean isPrototype = method.isAnnotationPresent(Prototype.class);
                    definitions.put(name, new BeanDefinition(config, method, isPrototype));
                }
            }
        }

        // 3. Сначала создаем BeanPostProcessor
        for (Map.Entry<String, BeanDefinition> entry : definitions.entrySet()) {
            BeanDefinition def = entry.getValue();
            if (BeanPostProcessor.class.isAssignableFrom(def.method.getReturnType())) {
                Object bean = createBean(entry.getKey(), def, new LinkedHashSet<>());
                singletons.put(entry.getKey(), bean);
                postProcessors.add((BeanPostProcessor) bean);
            }
        }

        // 4. Создаем остальные бины
        for (Map.Entry<String, BeanDefinition> entry : definitions.entrySet()) {
            if (!singletons.containsKey(entry.getKey())) {
                BeanDefinition def = entry.getValue();
                if (!def.isPrototype) {
                    Object bean = createBean(entry.getKey(), def, new LinkedHashSet<>());
                    singletons.put(entry.getKey(), bean);
                }
            }
        }
    }

    /**
     * Бин этого типа или его подтипа. Ни одного — {@link IllegalStateException} с текстом
     * {@code Нет бина типа <Тип>}; больше одного — {@link IllegalStateException}, в тексте имена всех кандидатов.
     */
    public <T> T getBean(Class<T> type) {
        List<String> candidates = new ArrayList<>();

        // Ищем среди синглтонов
        for (Map.Entry<String, Object> entry : singletons.entrySet()) {
            if (type.isInstance(entry.getValue())) {
                candidates.add(entry.getKey());
            }
        }

        // Также проверяем prototype-определения
        for (Map.Entry<String, BeanDefinition> entry : definitions.entrySet()) {
            if (entry.getValue().isPrototype && type.isAssignableFrom(entry.getValue().method.getReturnType())) {
                candidates.add(entry.getKey());
            }
        }

        if (candidates.isEmpty()) {
            throw new IllegalStateException("Нет бина типа " + type.getSimpleName());
        }
        if (candidates.size() > 1) {
            throw new IllegalStateException("Несколько кандидатов: " + candidates);
        }

        String name = candidates.get(0);
        BeanDefinition def = definitions.get(name);

        if (def.isPrototype) {
            @SuppressWarnings("unchecked")
            T bean = (T) createBean(name, def, new LinkedHashSet<>());
            return bean;
        }

        @SuppressWarnings("unchecked")
        T bean = (T) singletons.get(name);
        return bean;
    }

    private Object createBean(String name, BeanDefinition def, Set<String> path) {
        if (path.contains(name)) {
            List<String> cycle = new ArrayList<>(path);
            cycle.add(name);
            throw new IllegalStateException("Цикл зависимостей: " + String.join(" → ", cycle));
        }
        path.add(name);

        try {
            Parameter[] params = def.method.getParameters();
            Object[] args = new Object[params.length];
            for (int i = 0; i < params.length; i++) {
                Class<?> paramType = params[i].getType();
                args[i] = resolveDependency(paramType, path);
            }

            Object bean = def.method.invoke(def.configInstance, args);

            // Применяем постпроцессоры
            for (BeanPostProcessor pp : postProcessors) {
                bean = pp.afterInit(bean, name);
            }

            return bean;
        } catch (Exception e) {
            throw new IllegalStateException("Ошибка создания бина " + name, e);
        } finally {
            path.remove(name);
        }
    }

    private Object resolveDependency(Class<?> type, Set<String> path) {

        // Ищем среди уже созданных синглтонов
        for (Map.Entry<String, Object> entry : singletons.entrySet()) {
            if (type.isInstance(entry.getValue())) {
                return entry.getValue();
            }
        }

        // Ищем среди определений
        for (Map.Entry<String, BeanDefinition> entry : definitions.entrySet()) {
            if (type.isAssignableFrom(entry.getValue().method.getReturnType())) {
                BeanDefinition def = entry.getValue();
                if (def.isPrototype) {
                    return createBean(entry.getKey(), def, new LinkedHashSet<>(path));
                }
                if (!singletons.containsKey(entry.getKey())) {
                    Object bean = createBean(entry.getKey(), def, path);
                    singletons.put(entry.getKey(), bean);
                }
                return singletons.get(entry.getKey());
            }
        }

        throw new IllegalStateException("Нет бина типа " + type.getSimpleName() + " для внедрения");
    }

    private record BeanDefinition(Object configInstance, Method method, boolean isPrototype) {
    }
}