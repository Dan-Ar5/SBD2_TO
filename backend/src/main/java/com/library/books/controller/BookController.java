package com.library.books.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.library.auth.security.AuthMiddleware;
import com.library.books.dto.book.BookDetailResponse;
import com.library.books.dto.book.BookResponse;
import com.library.books.dto.book.CreateUpdateBookWithImageRequest;
import com.library.books.dto.book.FilterBookRequest;
import com.library.books.service.BookService;
import com.library.common.dto.PaginatedResponse;
import com.library.common.dto.PaginationRequest;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;
import com.library.users.model.RoleConstants;

public class BookController implements HttpHandler {
    private final BookService bookService;

    public BookController(BookService bookService) {
        // Inyección de dependencias
        this.bookService = bookService;
    }
    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            AuthMiddleware.requireAuth(ex);
            String path = ex.getRequestURI().getPath();
            String method = ex.getRequestMethod();

            // GET /api/books - Obtener todos los libros
            if ("GET".equals(method) && path.equals("/api/books")) {
                getAllBooks(ex);
                return;
            }

            // POST /api/books - Crear un nuevo libro
            if ("POST".equals(method) && path.equals("/api/books")) {
                createBook(ex);
                return;
            }

            // POST /api/books/filter - Filtrar libros
            if ("POST".equals(method) && path.equals("/api/books/filter")) {
                filterBooks(ex);
                return;
            }

            // GET /api/books/{id} - Obtener libro por ID
            if ("GET".equals(method) && path.startsWith("/api/books/")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 4) {
                    try {
                        long bookId = Long.parseLong(pathParts[3]);
                        getBookById(ex, bookId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de libro inválido", 400);
                        return;
                    }
                }
            }

            // PUT /api/books/{id} - Actualizar libro por ID
            if ("PUT".equals(method) && path.startsWith("/api/books/")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 4) {
                    try {
                        long bookId = Long.parseLong(pathParts[3]);
                        updateBook(ex, bookId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de libro inválido", 400);
                        return;
                    }
                }
            }

            // DELETE /api/books/{id} - Eliminar libro por ID
            if ("DELETE".equals(method) && path.startsWith("/api/books/")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 4) {
                    try {
                        long bookId = Long.parseLong(pathParts[3]);
                        deleteBook(ex, bookId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de libro inválido", 400);
                        return;
                    }
                }
            }

            JsonUtil.sendError(ex, "Endpoint no encontrado", 404);

        } catch (Exception e) {
            JsonUtil.sendError(ex, e.getMessage(), 500);
        }
    }

    private void getAllBooks(HttpExchange ex) throws IOException {
        try {
            // Obtener parámetros de query para paginación
            String query = ex.getRequestURI().getQuery();
            Map<String, String> params = parseQueryParams(query);
            
            // Crear objeto PaginationRequest con valores por defecto
            PaginationRequest pagination = new PaginationRequest();
            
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
            
            PaginatedResponse<BookResponse> books = bookService.getAllBooks(pagination);
            JsonUtil.sendResponse(ex, ApiResponse.success("Libros obtenidos exitosamente", books, 200));
            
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

    private void createBook(HttpExchange ex) throws IOException {
        try {
            // Verificar que el usuario tenga rol de ADMIN
            AuthMiddleware.requireRole(ex, RoleConstants.ADMIN);
            
            CreateUpdateBookWithImageRequest req = JsonUtil.readJson(ex, CreateUpdateBookWithImageRequest.class);
            bookService.createBook(req);
            JsonUtil.sendResponse(ex, ApiResponse.success("Libro creado exitosamente", null, 201));
        } catch (RuntimeException e) {
            JsonUtil.sendError(ex, e.getMessage(), 403);
        }
    }

    private void filterBooks(HttpExchange ex) throws IOException {
        FilterBookRequest req = JsonUtil.readJson(ex, FilterBookRequest.class);
        List<BookResponse> books = bookService.filterBooks(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Libros filtrados obtenidos exitosamente", books, 200));
    }

    private void getBookById(HttpExchange ex, long bookId) throws IOException {
        BookDetailResponse book = bookService.getBookById(bookId);
        if (book != null) {
            JsonUtil.sendResponse(ex, ApiResponse.success("Libro obtenido exitosamente", book, 200));
        } else {
            JsonUtil.sendError(ex, "Libro no encontrado", 404);
        }
    }

    private void updateBook(HttpExchange ex, long bookId) throws IOException {
        try {
            // Verificar que el usuario tenga rol de ADMIN
            AuthMiddleware.requireRole(ex, RoleConstants.ADMIN);
            
            CreateUpdateBookWithImageRequest req = JsonUtil.readJson(ex, CreateUpdateBookWithImageRequest.class);
            bookService.updateBook(bookId, req);
            JsonUtil.sendResponse(ex, ApiResponse.success("Libro actualizado exitosamente", null, 200));
        } catch (RuntimeException e) {
            JsonUtil.sendError(ex, e.getMessage(), 403);
        }
    }

    private void deleteBook(HttpExchange ex, long bookId) throws IOException {
        try {
            // Verificar que el usuario tenga rol de ADMIN
            AuthMiddleware.requireRole(ex, RoleConstants.ADMIN);
            
            bookService.deleteBook(bookId);
            JsonUtil.sendResponse(ex, ApiResponse.success("Libro eliminado exitosamente", null, 200));
        } catch (RuntimeException e) {
            JsonUtil.sendError(ex, e.getMessage(), 403);
        }
    }
}
