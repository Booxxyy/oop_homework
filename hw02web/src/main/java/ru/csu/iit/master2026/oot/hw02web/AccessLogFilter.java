package ru.csu.iit.master2026.oot.hw02web;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

// 4 задание
/**
 * Фильтр: логирует каждый запрос после обработки.
 */
public final class AccessLogFilter implements Filter {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Clock clock;
    private final Consumer<String> log;

    public AccessLogFilter(Clock clock, Consumer<String> log) {
        this.clock = clock;
        this.log = log;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        int status;
        try {
            chain.doFilter(request, response);
            status = httpResponse.getStatus();
        } catch (Exception e) {
            status = 500;
            logRequest(httpRequest, status);
            throw e;
        }

        logRequest(httpRequest, status);
    }

    private void logRequest(HttpServletRequest request, int status) {
        LocalTime time = LocalTime.ofInstant(clock.instant(), ZoneId.systemDefault());
        String method = request.getMethod();
        String path = request.getRequestURI();
        Object requestIdAttr = request.getAttribute("requestId");
        String requestId = requestIdAttr != null ? requestIdAttr.toString() : "-";

        String logLine = String.format("%s %s %s %d %s",
                time.format(TIME),
                method,
                path,
                status,
                requestId);

        log.accept(logLine);
    }
}