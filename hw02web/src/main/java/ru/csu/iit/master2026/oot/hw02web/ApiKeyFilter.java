package ru.csu.iit.master2026.oot.hw02web;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// 4 задание
/**
 * Фильтр: проверяет API-ключ в заголовке X-API-Key
 * Если ключ неверный - возвращает 401
 */
public final class ApiKeyFilter implements Filter {

    private static final String VALID_KEY = "secret-key-123";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String apiKey = ((HttpServletRequest) request).getHeader("X-API-Key");
        if (!VALID_KEY.equals(apiKey)) {
            ((HttpServletResponse) response).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Неверный API-ключ");
            return;
        }
        chain.doFilter(request, response);
    }
}