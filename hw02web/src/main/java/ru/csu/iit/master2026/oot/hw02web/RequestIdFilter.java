package ru.csu.iit.master2026.oot.hw02web;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.function.Supplier;

// 4 задание
/**
 * Фильтр: номер запроса. Берёт X-Request-Id из запроса или генерирует через ids.get().
 */
public final class RequestIdFilter implements Filter {

    private final Supplier<String> ids;

    public RequestIdFilter(Supplier<String> ids) {
        this.ids = ids;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestId = httpRequest.getHeader("X-Request-Id");
        if (requestId == null || requestId.isEmpty()) {
            requestId = ids.get();
        }

        httpRequest.setAttribute("requestId", requestId);
        httpResponse.setHeader("X-Request-Id", requestId);

        chain.doFilter(request, response);
    }
}