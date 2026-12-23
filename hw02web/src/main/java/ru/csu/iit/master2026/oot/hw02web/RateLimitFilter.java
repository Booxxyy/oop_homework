package ru.csu.iit.master2026.oot.hw02web;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

// 4 задание
/**
 * Фильтр: не больше perMinute запросов с одним ключом за календарную минуту
 */
public final class RateLimitFilter implements Filter {

    private final Clock clock;
    private final int perMinute;
    private final Map<String, MinuteCounter> counters = new HashMap<>();

    public RateLimitFilter(Clock clock, int perMinute) {
        this.clock = clock;
        this.perMinute = perMinute;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String apiKey = httpRequest.getHeader("X-Api-Key");
        if (apiKey == null) {
            chain.doFilter(request, response);
            return;
        }

        Instant now = clock.instant();
        LocalDateTime nowMinute = LocalDateTime.ofInstant(now, ZoneId.systemDefault())
                .truncatedTo(ChronoUnit.MINUTES);

        MinuteCounter counter = counters.computeIfAbsent(apiKey, k -> new MinuteCounter(nowMinute, 0));

        if (!counter.minute.equals(nowMinute)) {
            counter.minute = nowMinute;
            counter.count = 0;
        }

        if (counter.count >= perMinute) {
            httpResponse.setStatus(429);
            long secondsUntilNextMinute = 60 - now.getEpochSecond() % 60;
            httpResponse.setHeader("Retry-After", String.valueOf(secondsUntilNextMinute));
            return;
        }

        counter.count++;
        chain.doFilter(request, response);
    }

    private static class MinuteCounter {
        LocalDateTime minute;
        int count;

        MinuteCounter(LocalDateTime minute, int count) {
            this.minute = minute;
            this.count = count;
        }
    }
}