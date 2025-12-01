package com.library.common.http;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;
import com.library.common.config.Config;

public class CorsMiddleware extends Filter {

    private static final CorsMiddleware INSTANCE = new CorsMiddleware();

    private final List<String> allowedOrigins;

    private CorsMiddleware() {
        String origins = Config.get("cors.allowed.origins", "*");
        this.allowedOrigins = Arrays.asList(origins.split(","));
    }

    public static CorsMiddleware getInstance() {
        return INSTANCE;
    }

    @Override
    public String description() {
        return "CORS Filter";
    }

    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        String requestOrigin = exchange.getRequestHeaders().getFirst("Origin");

        if (requestOrigin != null && allowedOrigins.contains(requestOrigin)) {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", requestOrigin);
        }

        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");


        exchange.getResponseHeaders().add("Access-Control-Allow-Credentials", "true");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        chain.doFilter(exchange);
    }
}