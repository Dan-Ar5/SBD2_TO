package com.library.common.http;

import java.util.List;

import com.library.auth.controller.AuthController;
import com.library.users.controller.UserController;
import com.sun.net.httpserver.HttpServer;

public class Router {

    public static void registerRoutes(HttpServer server, AuthController authController, UserController userController) {
        CorsMiddleware cors = CorsMiddleware.getInstance();
        RequestLoggerMiddleware logger = RequestLoggerMiddleware.getInstance();

        server.createContext("/api/auth", new GlobalExceptionHandler(authController))
                .getFilters().addAll(List.of(cors, logger));

        server.createContext("/api/users", new GlobalExceptionHandler(userController))
                .getFilters().addAll(List.of(cors, logger));
    }
}