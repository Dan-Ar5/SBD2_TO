package com.library.common.http;

import java.io.IOException;
import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;

public class CorsMiddleware extends Filter {

    // 1. Instancia única creada al cargar la clase (Thread-safe por defecto en
    // Java)
    private static final CorsMiddleware INSTANCE = new CorsMiddleware();

    // 2. Constructor privado para evitar 'new CorsMiddleware()' desde fuera
    private CorsMiddleware() {
    }

    // 3. Método de acceso global
    public static CorsMiddleware getInstance() {
        return INSTANCE;
    }

    @Override
    public String description() {
        return "CORS Filter";
    }

    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        chain.doFilter(exchange);
    }
}