package ru.csu.iit.master2026.oot.hw02web;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

// 4 задание
/**
 * Фильтр: добавляет уникальный requestId в заголовок ответа
 */
public final class RequestIdFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String requestId = UUID.randomUUID().toString();
        ((HttpServletResponse) response).setHeader("X-Request-Id", requestId);
        chain.doFilter(request, response);
    }
}