package com.library.common.http;

import java.util.List;

import com.library.auth.controller.AuthController;
import com.sun.net.httpserver.HttpServer;

public class Router {

    public static void registerRoutes(HttpServer server, AuthController authController) {
        CorsMiddleware cors = CorsMiddleware.getInstance();
        RequestLoggerMiddleware logger = RequestLoggerMiddleware.getInstance();

        server.createContext("/api/auth", new GlobalExceptionHandler(authController))
                .getFilters().addAll(List.of(cors, logger));
    }
}