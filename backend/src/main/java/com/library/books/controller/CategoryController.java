package com.library.books.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.library.auth.security.AuthMiddleware;
import com.library.books.dto.category.CategoryResponse;
import com.library.books.dto.category.CreateUpdateCategoryRequest;
import com.library.books.dto.category.FilterCategoryRequest;
import com.library.books.service.CategoryService;
import com.library.common.dto.PaginatedResponse;
import com.library.common.dto.PaginationRequest;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;
import com.library.users.model.RoleConstants;

public class CategoryController implements HttpHandler {
    private final CategoryService categoryService;
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;    
    }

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
        try {
            // Obtener parámetros de query para paginación
            String query = ex.getRequestURI().getQuery();
            Map<String, String> params = parseQueryParams(query);
            
            // Crear objeto PaginationRequest con valores por defecto
            PaginationRequest pagination = new PaginationRequest();
            // Usar "category_id" como sortBy por defecto para categorías
            pagination.sortBy = "category_id";
            
            // Parsear parámetros si están presentes
            if (params.get("page") != null) {
                try {
                    pagination.page = Integer.parseInt(params.get("page"));
                } catch (NumberFormatException e) {
                    JsonUtil.sendError(ex, "Parámetro 'page' debe ser un número válido", 400);
                    return;
                }
            }
            
            if (params.get("size") != null) {
                try {
                    pagination.size = Integer.parseInt(params.get("size"));
                } catch (NumberFormatException e) {
                    JsonUtil.sendError(ex, "Parámetro 'size' debe ser un número válido", 400);
                    return;
                }
            }
            
            if (params.get("sortBy") != null) {
                pagination.sortBy = params.get("sortBy");
            }
            
            if (params.get("sortDir") != null) {
                pagination.sortDir = params.get("sortDir");
            }
            
            // Validar pagination
            if (!pagination.isValid()) {
                JsonUtil.sendError(ex, "Parámetros de paginación inválidos. Page debe ser >= 1, size debe ser entre 1 y 100", 400);
                return;
            }
            
            PaginatedResponse<CategoryResponse> categories = categoryService.getAllCategories(pagination);
            JsonUtil.sendResponse(ex, ApiResponse.success("Categorías obtenidas exitosamente", categories, 200));
            
        } catch (Exception e) {
            JsonUtil.sendError(ex, "Error interno del servidor: " + e.getMessage(), 500);
        }
    }
    
    // Método auxiliar para parsear parámetros de query
    private Map<String, String> parseQueryParams(String query) {
        Map<String, String> params = new java.util.HashMap<>();
        if (query != null && !query.isEmpty()) {
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                String[] keyValue = pair.split("=", 2);
                if (keyValue.length == 2) {
                    try {
                        String key = java.net.URLDecoder.decode(keyValue[0], "UTF-8");
                        String value = java.net.URLDecoder.decode(keyValue[1], "UTF-8");
                        params.put(key, value);
                    } catch (Exception e) {
                        // Ignorar parámetros mal formados
                    }
                }
            }
        }
        return params;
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
