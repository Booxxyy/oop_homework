package ru.csu.iit.master2026.oot.hw02web;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

// 4 задание
/**
 * Фильтр: проверка API-ключа. Если нет или неизвестен то 401
 */
public final class ApiKeyFilter implements Filter {

    private final Set<String> keys;

    public ApiKeyFilter(Set<String> keys) {
        this.keys = keys;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String apiKey = httpRequest.getHeader("X-Api-Key");
        if (apiKey == null || !keys.contains(apiKey)) {
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            httpResponse.getWriter().write("Нужен ключ API");
            return;
        }

        chain.doFilter(request, response);
    }
}