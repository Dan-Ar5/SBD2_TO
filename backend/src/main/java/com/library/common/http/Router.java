package com.library.common.http;

import com.library.auth.controller.AuthController;
//import com.library.books.controller.BookController;
//import com.library.books.controller.CategoryController;
import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

public class Router {
    private static void register(HttpServer server, String path, HttpHandler handler) {
        HttpContext context = server.createContext(path, handler);
        context.getFilters().add(new CorsMiddleware());
        context.getFilters().add(new RequestLoggerMiddleware());
    }

    public static void registerRoutes(HttpServer server) {
        // Static file serving for images
        server.createContext("/uploads/", new StaticFileHandler());
        
        // Auth routes
        register(server, "/api/auth/register", new AuthController());
        register(server, "/api/auth/activate", new AuthController());
        register(server, "/api/auth/resend-activation", new AuthController());
        register(server, "/api/auth/login", new AuthController());
        register(server, "/api/auth/refresh", new AuthController());
        register(server, "/api/auth/logout", new AuthController());
        register(server, "/api/auth/profile", new AuthController());
        register(server, "/api/auth/change-password", new AuthController());
        register(server, "/api/auth/reset-password", new AuthController());
        register(server, "/api/auth/reset-password/confirm", new AuthController());
        
        // Book routes
        //register(server, "/api/books", new BookController());
        //register(server, "/api/books/filter", new BookController());
        
        // Category routes
        //register(server, "/api/categories", new CategoryController());
        //register(server, "/api/categories/filter", new CategoryController());
    }
}