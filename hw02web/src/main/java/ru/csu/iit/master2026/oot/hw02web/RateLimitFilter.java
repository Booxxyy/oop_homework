package ru.csu.iit.master2026.oot.hw02web;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

// 4 задание
/**
 * Фильтр: ограничивает количество запросов с одного IP
 * Максимум 10 запросов в минуту
 */
public final class RateLimitFilter implements Filter {

    private static final int MAX_REQUESTS = 10;
    private final Map<String, AtomicInteger> requestCounts = new ConcurrentHashMap<>();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String ip = ((HttpServletRequest) request).getRemoteAddr();
        AtomicInteger count = requestCounts.computeIfAbsent(ip, k -> new AtomicInteger(0));

        if (count.incrementAndGet() > MAX_REQUESTS) {
            ((HttpServletResponse) response).sendError(429, "Превышен лимит запросов");
            return;
        }

        chain.doFilter(request, response);
    }
}