package com.library.common.http;

import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;

public class Router {
    private static void register(HttpServer server, String path, HttpHandler handler) {
        HttpContext context = server.createContext(path, handler);

        // Middlewares globales aplicados automáticamente
        context.getFilters().add(new CorsMiddleware());
        context.getFilters().add(new RequestLoggerMiddleware());
    }

    public static void registerRoutes(HttpServer server) {

    }
}