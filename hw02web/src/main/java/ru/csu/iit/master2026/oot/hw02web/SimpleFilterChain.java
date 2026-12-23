package ru.csu.iit.master2026.oot.hw02web;

import jakarta.servlet.*;
import java.io.IOException;
import java.util.List;

// 4 задание
/**
 * Простая реализация FilterChain для тестирования фильтров
 */
public final class SimpleFilterChain implements FilterChain {

    private final List<Filter> filters;
    private int index = 0;

    public SimpleFilterChain(List<Filter> filters) {
        this.filters = filters;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response)
            throws IOException, ServletException {
        if (index < filters.size()) {
            Filter filter = filters.get(index++);
            filter.doFilter(request, response, this);
        }
    }
}