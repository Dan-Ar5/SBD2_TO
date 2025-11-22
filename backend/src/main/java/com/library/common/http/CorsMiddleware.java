package com.library.common.http;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import com.library.common.config.Config;
import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;

public class CorsMiddleware extends Filter {

    private static final List<String> ALLOWED_ORIGINS = loadAllowedOrigins();

    private static List<String> loadAllowedOrigins() {
        String raw = Config.get("cors.allowed.origins");
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        return Arrays.asList(raw.split(","));
    }

    @Override
    public String description() {
        return "CORS Security Filter (properties-based)";
    }

    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {

        String origin = exchange.getRequestHeaders().getFirst("Origin");

        if (origin != null && ALLOWED_ORIGINS.contains(origin)) {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", origin);
        }

        exchange.getResponseHeaders().add("Access-Control-Allow-Credentials", "true");
        exchange.getResponseHeaders().add(
                "Access-Control-Allow-Headers",
                "Origin, Content-Type, Accept, Authorization");
        exchange.getResponseHeaders().add(
                "Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        chain.doFilter(exchange);
    }
}