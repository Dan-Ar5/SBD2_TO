package com.library.books.controller;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.library.auth.security.AuthMiddleware;
import com.library.books.dto.book.BookFilterRequest;
import com.library.books.dto.book.BookRequest;
import com.library.books.service.BookService;
import com.library.common.dto.PaginationRequest;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;
import com.library.users.model.Role;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class BookController implements HttpHandler {

    private final BookService bookService;
    private final AuthMiddleware authMiddleware;

    public BookController(BookService bookService, AuthMiddleware authMiddleware) {
        this.bookService = bookService;
        this.authMiddleware = authMiddleware;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();

        if (path.equals("/api/books") && "GET".equals(method)) {
            getAllBooks(ex);
        } else if (path.equals("/api/books") && "POST".equals(method)) {
            authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            createBook(ex);
        } else if (path.matches("/api/books/\\d+") && "GET".equals(method)) {
            getBookById(ex, extractId(path));
        } else if (path.matches("/api/books/\\d+") && "PUT".equals(method)) {
            authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            updateBook(ex, extractId(path));
        } else if (path.matches("/api/books/\\d+") && "DELETE".equals(method)) {
            authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            deleteBook(ex, extractId(path));
        } else {
            JsonUtil.sendError(ex, "Endpoint no encontrado", 404);
        }
    }

    private void getAllBooks(HttpExchange ex) throws IOException {
        String query = ex.getRequestURI().getQuery();
        BookFilterRequest req = new BookFilterRequest();
        PaginationRequest base = PaginationRequest.fromQuery(query);
        req.page = base.page;
        req.size = base.size;
        req.sortBy = base.sortBy;
        req.sortDir = base.sortDir;

        Map<String, String> params = parseQueryParams(query);
        if (params.containsKey("search"))
            req.search = params.get("search");
        if (params.containsKey("category"))
            req.categoryId = Long.parseLong(params.get("category"));

        var response = bookService.getAllBooks(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Libros listados", response, 200));
    }

    private void getBookById(HttpExchange ex, long id) throws IOException {
        var response = bookService.getBookById(id);
        JsonUtil.sendResponse(ex, ApiResponse.success("Libro encontrado", response, 200));
    }

    private void createBook(HttpExchange ex) throws IOException {
        var req = JsonUtil.readJson(ex, BookRequest.class);
        bookService.createBook(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Libro creado", null, 201));
    }

    private void updateBook(HttpExchange ex, long id) throws IOException {
        var req = JsonUtil.readJson(ex, BookRequest.class);
        bookService.updateBook(id, req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Libro actualizado", null, 200));
    }

    private void deleteBook(HttpExchange ex, long id) throws IOException {
        bookService.deleteBook(id);
        JsonUtil.sendResponse(ex, ApiResponse.success("Libro eliminado", null, 200));
    }

    private long extractId(String path) {
        String[] parts = path.split("/");
        return Long.parseLong(parts[parts.length - 1]);
    }

    private Map<String, String> parseQueryParams(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.isEmpty())
            return params;
        for (String pair : query.split("&")) {
            String[] idx = pair.split("=");
            if (idx.length == 2) {
                try {
                    params.put(URLDecoder.decode(idx[0], StandardCharsets.UTF_8),
                            URLDecoder.decode(idx[1], StandardCharsets.UTF_8));
                } catch (Exception ignored) {
                }
            }
        }
        return params;
    }
}