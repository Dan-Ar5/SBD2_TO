package com.library.common.http;

import java.util.List;

import com.library.auth.controller.AuthController;
import com.library.books.controller.CategoryController;
import com.library.loans.controller.LoanController;
import com.library.books.controller.AuthorController;
import com.library.books.controller.BookController;
import com.library.books.controller.CategoryController;
import com.library.users.controller.UserController;
import com.sun.net.httpserver.HttpServer;


public class Router {

    public static void registerRoutes(
            HttpServer server,
            AuthController authController,
            CategoryController categoryController,
            AuthorController authorController,
            BookController bookController,
            LoanController loanController,
            UserController userController) {

        CorsMiddleware cors = CorsMiddleware.getInstance();
        RequestLoggerMiddleware logger = RequestLoggerMiddleware.getInstance();

        server.createContext("/api/auth", new GlobalExceptionHandler(authController))
                .getFilters().addAll(List.of(cors, logger));

        server.createContext("/api/categories", new GlobalExceptionHandler(categoryController))
                .getFilters().addAll(List.of(cors, logger));

        server.createContext("/api/authors", new GlobalExceptionHandler(authorController))
                .getFilters().addAll(List.of(cors, logger));

        server.createContext("/api/books", new GlobalExceptionHandler(bookController))
                .getFilters().addAll(List.of(cors, logger));
        server.createContext("/api/loans", new GlobalExceptionHandler(loanController))
                .getFilters().addAll(List.of(cors, logger));

        server.createContext("/api/users", new GlobalExceptionHandler(userController))
                .getFilters().addAll(List.of(cors, logger));
    }
}