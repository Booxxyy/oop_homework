package ru.csu.iit.master2026.oot.hw02web;

import jakarta.servlet.*;
import java.io.IOException;
import java.util.List;

// 4 задание
/**
 * Цепочка фильтров: проводит запрос через все фильтры, затем через сервлет
 */
public final class SimpleFilterChain implements FilterChain {

    private final List<Filter> filters;
    private final Servlet servlet;
    private int index = 0;
    private boolean completed = false;

    public SimpleFilterChain(List<Filter> filters, Servlet servlet) {
        this.filters = filters;
        this.servlet = servlet;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response)
            throws IOException, ServletException {
        if (completed) {
            throw new IllegalStateException("Цепочка уже завершена");
        }

        if (index < filters.size()) {
            Filter filter = filters.get(index++);
            filter.doFilter(request, response, this);
        } else {
            completed = true;
            servlet.service(request, response);
        }
    }
}