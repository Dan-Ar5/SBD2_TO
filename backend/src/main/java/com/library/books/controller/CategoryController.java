package com.library.books.controller;

import java.io.IOException;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.library.auth.security.AuthMiddleware;
import com.library.books.dto.category.CategoryResponse;
import com.library.books.dto.category.CreateUpdateCategoryRequest;
import com.library.books.dto.category.FilterCategoryRequest;
import com.library.books.service.CategoryService;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;
import com.library.users.model.RoleConstants;

public class CategoryController implements HttpHandler {
    private final CategoryService categoryService = new CategoryService();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            AuthMiddleware.requireAuth(ex);
            String path = ex.getRequestURI().getPath();
            String method = ex.getRequestMethod();

            // GET /api/categories - Obtener todas las categorías
            if ("GET".equals(method) && path.equals("/api/categories")) {
                getAllCategories(ex);
                return;
            }

            // POST /api/categories - Crear una nueva categoría
            if ("POST".equals(method) && path.equals("/api/categories")) {
                createCategory(ex);
                return;
            }

            // POST /api/categories/filter - Filtrar categorías
            if ("POST".equals(method) && path.equals("/api/categories/filter")) {
                filterCategories(ex);
                return;
            }

            // GET /api/categories/{id} - Obtener categoría por ID
            if ("GET".equals(method) && path.startsWith("/api/categories/")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 4) {
                    try {
                        long categoryId = Long.parseLong(pathParts[3]);
                        getCategoryById(ex, categoryId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de categoría inválido", 400);
                        return;
                    }
                }
            }

            // PUT /api/categories/{id} - Actualizar categoría por ID
            if ("PUT".equals(method) && path.startsWith("/api/categories/")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 4) {
                    try {
                        long categoryId = Long.parseLong(pathParts[3]);
                        updateCategory(ex, categoryId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de categoría inválido", 400);
                        return;
                    }
                }
            }

            // DELETE /api/categories/{id} - Eliminar categoría por ID
            if ("DELETE".equals(method) && path.startsWith("/api/categories/")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 4) {
                    try {
                        long categoryId = Long.parseLong(pathParts[3]);
                        deleteCategory(ex, categoryId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de categoría inválido", 400);
                        return;
                    }
                }
            }

            JsonUtil.sendError(ex, "Endpoint no encontrado", 404);

        } catch (Exception e) {
            JsonUtil.sendError(ex, e.getMessage(), 500);
        }
    }

    private void getAllCategories(HttpExchange ex) throws IOException {
        List<CategoryResponse> categories = categoryService.getAllCategories();
        JsonUtil.sendResponse(ex, ApiResponse.success("Categorías obtenidas exitosamente", categories, 200));
    }

    private void createCategory(HttpExchange ex) throws IOException {
        try {
            // Verificar que el usuario tenga rol de ADMIN
            AuthMiddleware.requireRole(ex, RoleConstants.ADMIN);
            
            CreateUpdateCategoryRequest req = JsonUtil.readJson(ex, CreateUpdateCategoryRequest.class);
            categoryService.createCategory(req);
            JsonUtil.sendResponse(ex, ApiResponse.success("Categoría creada exitosamente", null, 201));
        } catch (RuntimeException e) {
            JsonUtil.sendError(ex, e.getMessage(), 403);
        }
    }

    private void filterCategories(HttpExchange ex) throws IOException {
        FilterCategoryRequest req = JsonUtil.readJson(ex, FilterCategoryRequest.class);
        List<CategoryResponse> categories = categoryService.filterCategories(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Categorías filtradas obtenidas exitosamente", categories, 200));
    }

    private void getCategoryById(HttpExchange ex, long categoryId) throws IOException {
        CategoryResponse category = categoryService.getCategoryById(categoryId);
        if (category != null) {
            JsonUtil.sendResponse(ex, ApiResponse.success("Categoría obtenida exitosamente", category, 200));
        } else {
            JsonUtil.sendError(ex, "Categoría no encontrada", 404);
        }
    }

    private void updateCategory(HttpExchange ex, long categoryId) throws IOException {
        try {
            // Verificar que el usuario tenga rol de ADMIN
            AuthMiddleware.requireRole(ex, RoleConstants.ADMIN);
            
            CreateUpdateCategoryRequest req = JsonUtil.readJson(ex, CreateUpdateCategoryRequest.class);
            categoryService.updateCategory(categoryId, req);
            JsonUtil.sendResponse(ex, ApiResponse.success("Categoría actualizada exitosamente", null, 200));
        } catch (RuntimeException e) {
            JsonUtil.sendError(ex, e.getMessage(), 403);
        }
    }

    private void deleteCategory(HttpExchange ex, long categoryId) throws IOException {
        try {
            // Verificar que el usuario tenga rol de ADMIN
            AuthMiddleware.requireRole(ex, RoleConstants.ADMIN);
            
            categoryService.deleteCategory(categoryId);
            JsonUtil.sendResponse(ex, ApiResponse.success("Categoría eliminada exitosamente", null, 200));
        } catch (RuntimeException e) {
            JsonUtil.sendError(ex, e.getMessage(), 403);
        }
    }
}
