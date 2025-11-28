    package com.library.books.controller;

import java.io.IOException;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.library.auth.security.AuthMiddleware;
import com.library.books.dto.author.AuthorResponse;
import com.library.books.dto.author.CreateUpdateAuthorRequest;
import com.library.books.service.AuthorService;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;

public class AuthorController implements HttpHandler {
    private final AuthorService authorService;
    private final AuthMiddleware authMiddleware;

    public AuthorController(AuthorService authorService, AuthMiddleware authMiddleware) {
        this.authorService = authorService;
        this.authMiddleware = authMiddleware;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            authMiddleware.requireAuth(ex);
            String path = ex.getRequestURI().getPath();
            String method = ex.getRequestMethod();

            // GET /api/authors - Obtener todos los autores
            if ("GET".equals(method) && path.equals("/api/authors")) {
                getAllAuthors(ex);
                return;
            }

            // POST /api/authors - Crear un nuevo autor
            if ("POST".equals(method) && path.equals("/api/authors")) {
                createAuthor(ex);
                return;
            }

            // GET /api/authors/{id} - Obtener autor por ID
            if ("GET".equals(method) && path.startsWith("/api/authors/")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 4) {
                    try {
                        long authorId = Long.parseLong(pathParts[3]);
                        getAuthorById(ex, authorId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de autor inválido", 400);
                        return;
                    }
                }
            }

            // PUT /api/authors/{id} - Actualizar autor por ID
            if ("PUT".equals(method) && path.startsWith("/api/authors/")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 4) {
                    try {
                        long authorId = Long.parseLong(pathParts[3]);
                        updateAuthor(ex, authorId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de autor inválido", 400);
                        return;
                    }
                }
            }

            // DELETE /api/authors/{id} - Eliminar autor por ID
            if ("DELETE".equals(method) && path.startsWith("/api/authors/")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 4) {
                    try {
                        long authorId = Long.parseLong(pathParts[3]);
                        deleteAuthor(ex, authorId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de autor inválido", 400);
                        return;
                    }
                }
            }

            // Ruta no encontrada
            JsonUtil.sendError(ex, "Ruta no encontrada", 404);

        } catch (Exception e) {
            System.err.println("Error en AuthorController: " + e.getMessage());
            e.printStackTrace();
            JsonUtil.sendError(ex, "Error interno del servidor", 500);
        }
    }

    /**
     * GET /api/authors - Obtener todos los autores
     */
    private void getAllAuthors(HttpExchange ex) throws IOException {
        try {
            List<AuthorResponse> authors = authorService.findAll();
            ApiResponse<List<AuthorResponse>> response = ApiResponse.success(
                "Autores obtenidos exitosamente",
                authors,
                200
            );
            JsonUtil.sendResponse(ex, response);
        } catch (Exception e) {
            System.err.println("Error obteniendo todos los autores: " + e.getMessage());
            JsonUtil.sendError(ex, "Error obteniendo autores", 500);
        }
    }

    /**
     * POST /api/authors - Crear un nuevo autor
     */
    private void createAuthor(HttpExchange ex) throws IOException {
        try {
            CreateUpdateAuthorRequest request = JsonUtil.readJson(ex, CreateUpdateAuthorRequest.class);
            
            // Validaciones básicas
            if (request.firstName == null || request.firstName.trim().isEmpty()) {
                JsonUtil.sendError(ex, "El nombre es requerido", 400);
                return;
            }
            
            if (request.lastName == null || request.lastName.trim().isEmpty()) {
                JsonUtil.sendError(ex, "El apellido es requerido", 400);
                return;
            }

            authorService.createAuthor(request);
            
            ApiResponse<String> response = ApiResponse.success(
                "Autor creado exitosamente",
                null,
                201
            );
            JsonUtil.sendResponse(ex, response);
        } catch (Exception e) {
            System.err.println("Error creando autor: " + e.getMessage());
            JsonUtil.sendError(ex, "Error creando autor", 500);
        }
    }

    /**
     * GET /api/authors/{id} - Obtener autor por ID
     */
    private void getAuthorById(HttpExchange ex, long authorId) throws IOException {
        try {
            AuthorResponse author = authorService.findById(authorId);
            
            if (author == null) {
                JsonUtil.sendError(ex, "Autor no encontrado", 404);
                return;
            }

            ApiResponse<AuthorResponse> response = ApiResponse.success(
                "Autor obtenido exitosamente",
                author,
                200
            );
            JsonUtil.sendResponse(ex, response);
        } catch (Exception e) {
            System.err.println("Error obteniendo autor por ID: " + e.getMessage());
            JsonUtil.sendError(ex, "Error obteniendo autor", 500);
        }
    }

    /**
     * PUT /api/authors/{id} - Actualizar autor por ID
     */
    private void updateAuthor(HttpExchange ex, long authorId) throws IOException {
        try {
            CreateUpdateAuthorRequest request = JsonUtil.readJson(ex, CreateUpdateAuthorRequest.class);
            
            // Validaciones básicas
            if (request.firstName == null || request.firstName.trim().isEmpty()) {
                JsonUtil.sendError(ex, "El nombre es requerido", 400);
                return;
            }
            
            if (request.lastName == null || request.lastName.trim().isEmpty()) {
                JsonUtil.sendError(ex, "El apellido es requerido", 400);
                return;
            }

            authorService.updateAuthor(authorId, request);
            
            ApiResponse<String> response = ApiResponse.success(
                "Autor actualizado exitosamente",
                null,
                200
            );
            JsonUtil.sendResponse(ex, response);
        } catch (Exception e) {
            System.err.println("Error actualizando autor: " + e.getMessage());
            JsonUtil.sendError(ex, "Error actualizando autor", 500);
        }
    }

    /**
     * DELETE /api/authors/{id} - Eliminar autor por ID
     */
    private void deleteAuthor(HttpExchange ex, long authorId) throws IOException {
        try {
            authorService.deleteAuthor(authorId);
            
            ApiResponse<String> response = ApiResponse.success(
                "Autor eliminado exitosamente",
                null,
                200
            );
            JsonUtil.sendResponse(ex, response);
        } catch (Exception e) {
            System.err.println("Error eliminando autor: " + e.getMessage());
            JsonUtil.sendError(ex, "Error eliminando autor", 500);
        }
    }
}