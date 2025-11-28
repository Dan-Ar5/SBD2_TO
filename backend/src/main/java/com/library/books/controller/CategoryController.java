package com.library.books.controller;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.library.auth.security.AuthMiddleware;
import com.library.books.dto.category.CategoryFilterRequest;
import com.library.books.dto.category.CategoryRequest;
import com.library.books.service.CategoryService;
import com.library.common.dto.PaginationRequest;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;
import com.library.users.model.Role;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class CategoryController implements HttpHandler {

    private final CategoryService categoryService;
    private final AuthMiddleware authMiddleware;

    public CategoryController(CategoryService categoryService, AuthMiddleware authMiddleware) {
        this.categoryService = categoryService;
        this.authMiddleware = authMiddleware;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();

        if (path.equals("/api/categories") && "GET".equals(method)) {
            getAllCategories(ex);
        }

        else if (path.matches("/api/categories/\\d+") && "GET".equals(method)) {
            getCategoryById(ex, extractId(path));
        }

        else if (path.equals("/api/categories") && "POST".equals(method)) {
            authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            createCategory(ex);
        }

        else if (path.matches("/api/categories/\\d+") && "PUT".equals(method)) {
            authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            updateCategory(ex, extractId(path));
        }

        else if (path.matches("/api/categories/\\d+") && "DELETE".equals(method)) {
            authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            deleteCategory(ex, extractId(path));
        }

        else {
            JsonUtil.sendError(ex, "Endpoint no encontrado", 404);
        }
    }

    private void getAllCategories(HttpExchange ex) throws IOException {
        String query = ex.getRequestURI().getQuery();

        CategoryFilterRequest req = buildFilterRequest(query);

        var response = categoryService.getAllCategories(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Categorías listadas", response, 200));
    }

    private void getCategoryById(HttpExchange ex, long id) throws IOException {
        var response = categoryService.getCategoryById(id);
        JsonUtil.sendResponse(ex, ApiResponse.success("Categoría encontrada", response, 200));
    }

    private void createCategory(HttpExchange ex) throws IOException {
        var req = JsonUtil.readJson(ex, CategoryRequest.class);
        categoryService.createCategory(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Categoría creada exitosamente", null, 201));
    }

    private void updateCategory(HttpExchange ex, long id) throws IOException {
        var req = JsonUtil.readJson(ex, CategoryRequest.class);
        categoryService.updateCategory(id, req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Categoría actualizada correctamente", null, 200));
    }

    private void deleteCategory(HttpExchange ex, long id) throws IOException {
        categoryService.deleteCategory(id);
        JsonUtil.sendResponse(ex, ApiResponse.success("Categoría eliminada", null, 200));
    }

    private long extractId(String path) {
        String[] parts = path.split("/");
        return Long.parseLong(parts[parts.length - 1]);
    }

    private CategoryFilterRequest buildFilterRequest(String query) {
        CategoryFilterRequest req = new CategoryFilterRequest();

        PaginationRequest base = PaginationRequest.fromQuery(query);
        req.page = base.page;
        req.size = base.size;
        req.sortBy = base.sortBy;
        req.sortDir = base.sortDir;

        Map<String, String> params = parseQueryParams(query);
        if (params.containsKey("search")) {
            req.search = params.get("search");
        }

        return req;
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