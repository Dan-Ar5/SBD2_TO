package com.library.books.controller;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.library.auth.security.AuthMiddleware;
import com.library.books.dto.author.AuthorFilterRequest;
import com.library.books.dto.author.AuthorRequest;
import com.library.books.service.AuthorService;
import com.library.common.dto.PaginationRequest;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;
import com.library.users.model.Role;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class AuthorController implements HttpHandler {

    private final AuthorService authorService;
    private final AuthMiddleware authMiddleware;

    public AuthorController(AuthorService authorService, AuthMiddleware authMiddleware) {
        this.authorService = authorService;
        this.authMiddleware = authMiddleware;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();

        if (path.equals("/api/authors") && "GET".equals(method)) {
            getAllAuthors(ex);
        }
        else if (path.matches("/api/authors/\\d+") && "GET".equals(method)) {
            getAuthorById(ex, extractId(path));
        }
        else if (path.equals("/api/authors") && "POST".equals(method)) {
            authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            createAuthor(ex);
        }
        else if (path.matches("/api/authors/\\d+") && "PUT".equals(method)) {
            authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            updateAuthor(ex, extractId(path));
        }
        else if (path.matches("/api/authors/\\d+") && "DELETE".equals(method)) {
            authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            deleteAuthor(ex, extractId(path));
        } else {
            JsonUtil.sendError(ex, "Endpoint no encontrado", 404);
        }
    }

    private void getAllAuthors(HttpExchange ex) throws IOException {
        String query = ex.getRequestURI().getQuery();
        AuthorFilterRequest req = new AuthorFilterRequest();
        PaginationRequest base = PaginationRequest.fromQuery(query);
        req.page = base.page;
        req.size = base.size;
        req.sortBy = base.sortBy;
        req.sortDir = base.sortDir;

        Map<String, String> params = parseQueryParams(query);
        if (params.containsKey("search"))
            req.search = params.get("search");

        var response = authorService.getAllAuthors(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Autores listados", response, 200));
    }

    private void getAuthorById(HttpExchange ex, long id) throws IOException {
        var response = authorService.getAuthorById(id);
        JsonUtil.sendResponse(ex, ApiResponse.success("Autor encontrado", response, 200));
    }

    private void createAuthor(HttpExchange ex) throws IOException {
        var req = JsonUtil.readJson(ex, AuthorRequest.class);
        authorService.createAuthor(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Autor creado", null, 201));
    }

    private void updateAuthor(HttpExchange ex, long id) throws IOException {
        var req = JsonUtil.readJson(ex, AuthorRequest.class);
        authorService.updateAuthor(id, req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Autor actualizado", null, 200));
    }

    private void deleteAuthor(HttpExchange ex, long id) throws IOException {
        authorService.deleteAuthor(id);
        JsonUtil.sendResponse(ex, ApiResponse.success("Autor eliminado", null, 200));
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