package com.library.common.http;

import java.io.IOException;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;

public class RequestLoggerMiddleware extends Filter {

    @Override
    public String description() {
        return "Request Logger Middleware";
    }

    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        long start = System.currentTimeMillis();

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String client = exchange.getRemoteAddress().getAddress().getHostAddress();

        chain.doFilter(exchange);

        long duration = System.currentTimeMillis() - start;

        int status = 0;
        try {
            status = exchange.getResponseCode();
        } catch (Exception ignored) {
        }

        System.out.printf("[%d ms] %s %s -> %d (IP: %s)%n",
                duration, method, path, status, client);
    }
}