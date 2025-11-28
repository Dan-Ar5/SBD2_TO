package com.library.books.controller;

import java.io.IOException;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.library.auth.security.AuthMiddleware;
import com.library.books.dto.rating.CreateUpdateRatingRequest;
import com.library.books.dto.rating.RatingResponse;
import com.library.books.service.RatingService;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;

public class RatingController implements HttpHandler {
    private final RatingService ratingService;
    private final AuthMiddleware authMiddleware;

    public RatingController(RatingService ratingService, AuthMiddleware authMiddleware) {
        this.ratingService = ratingService;
        this.authMiddleware = authMiddleware;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            authMiddleware.requireAuth(ex);
            String path = ex.getRequestURI().getPath();
            String method = ex.getRequestMethod();

            // GET /api/ratings - Obtener todas las calificaciones
            if ("GET".equals(method) && path.equals("/api/ratings")) {
                getAllRatings(ex);
                return;
            }

            // POST /api/ratings - Crear una nueva calificación
            if ("POST".equals(method) && path.equals("/api/ratings")) {
                createRating(ex);
                return;
            }

            // GET /api/ratings/{id} - Obtener calificación por ID
            if ("GET".equals(method) && path.startsWith("/api/ratings/")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 4) {
                    try {
                        long ratingId = Long.parseLong(pathParts[3]);
                        getRatingById(ex, ratingId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de calificación inválido", 400);
                        return;
                    }
                }
            }

            // PUT /api/ratings/{id} - Actualizar calificación por ID
            if ("PUT".equals(method) && path.startsWith("/api/ratings/")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 4) {
                    try {
                        long ratingId = Long.parseLong(pathParts[3]);
                        updateRating(ex, ratingId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de calificación inválido", 400);
                        return;
                    }
                }
            }

            // DELETE /api/ratings/{id} - Eliminar calificación por ID
            if ("DELETE".equals(method) && path.startsWith("/api/ratings/")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 4) {
                    try {
                        long ratingId = Long.parseLong(pathParts[3]);
                        deleteRating(ex, ratingId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de calificación inválido", 400);
                        return;
                    }
                }
            }

            // Ruta no encontrada
            JsonUtil.sendError(ex, "Ruta no encontrada", 404);

        } catch (Exception e) {
            System.err.println("Error en RatingController: " + e.getMessage());
            e.printStackTrace();
            JsonUtil.sendError(ex, "Error interno del servidor", 500);
        }
    }

    /**
     * GET /api/ratings - Obtener todas las calificaciones
     */
    private void getAllRatings(HttpExchange ex) throws IOException {
        try {
            List<RatingResponse> ratings = ratingService.findAll();
            ApiResponse<List<RatingResponse>> response = ApiResponse.success(
                "Calificaciones obtenidas exitosamente",
                ratings,
                200
            );
            JsonUtil.sendResponse(ex, response);
        } catch (Exception e) {
            System.err.println("Error obteniendo todas las calificaciones: " + e.getMessage());
            JsonUtil.sendError(ex, "Error obteniendo calificaciones", 500);
        }
    }

    /**
     * POST /api/ratings - Crear una nueva calificación
     */
    private void createRating(HttpExchange ex) throws IOException {
        try {
            CreateUpdateRatingRequest request = JsonUtil.readJson(ex, CreateUpdateRatingRequest.class);
            
            // Validaciones básicas
            if (request.rating < 1 || request.rating > 5) {
                JsonUtil.sendError(ex, "La calificación debe estar entre 1 y 5", 400);
                return;
            }
            
            if (request.userId <= 0 || request.bookId <= 0) {
                JsonUtil.sendError(ex, "ID de usuario e ID de libro son requeridos", 400);
                return;
            }

            ratingService.createRating(request);
            
            ApiResponse<String> response = ApiResponse.success(
                "Calificación creada exitosamente",
                null,
                201
            );
            JsonUtil.sendResponse(ex, response);
        } catch (Exception e) {
            System.err.println("Error creando calificación: " + e.getMessage());
            JsonUtil.sendError(ex, "Error creando calificación", 500);
        }
    }

    /**
     * GET /api/ratings/{id} - Obtener calificación por ID
     */
    private void getRatingById(HttpExchange ex, long ratingId) throws IOException {
        try {
            RatingResponse rating = ratingService.findById(ratingId);
            
            if (rating == null) {
                JsonUtil.sendError(ex, "Calificación no encontrada", 404);
                return;
            }

            ApiResponse<RatingResponse> response = ApiResponse.success(
                "Calificación obtenida exitosamente",
                rating,
                200
            );
            JsonUtil.sendResponse(ex, response);
        } catch (Exception e) {
            System.err.println("Error obteniendo calificación por ID: " + e.getMessage());
            JsonUtil.sendError(ex, "Error obteniendo calificación", 500);
        }
    }

    /**
     * PUT /api/ratings/{id} - Actualizar calificación por ID
     */
    private void updateRating(HttpExchange ex, long ratingId) throws IOException {
        try {
            CreateUpdateRatingRequest request = JsonUtil.readJson(ex, CreateUpdateRatingRequest.class);
            
            // Validaciones básicas
            if (request.rating < 1 || request.rating > 5) {
                JsonUtil.sendError(ex, "La calificación debe estar entre 1 y 5", 400);
                return;
            }
            
            if (request.userId <= 0 || request.bookId <= 0) {
                JsonUtil.sendError(ex, "ID de usuario e ID de libro son requeridos", 400);
                return;
            }

            ratingService.updateRating(ratingId, request);
            
            ApiResponse<String> response = ApiResponse.success(
                "Calificación actualizada exitosamente",
                null,
                200
            );
            JsonUtil.sendResponse(ex, response);
        } catch (Exception e) {
            System.err.println("Error actualizando calificación: " + e.getMessage());
            JsonUtil.sendError(ex, "Error actualizando calificación", 500);
        }
    }

    /**
     * DELETE /api/ratings/{id} - Eliminar calificación por ID
     */
    private void deleteRating(HttpExchange ex, long ratingId) throws IOException {
        try {
            ratingService.deleteRating(ratingId);
            
            ApiResponse<String> response = ApiResponse.success(
                "Calificación eliminada exitosamente",
                null,
                200
            );
            JsonUtil.sendResponse(ex, response);
        } catch (Exception e) {
            System.err.println("Error eliminando calificación: " + e.getMessage());
            JsonUtil.sendError(ex, "Error eliminando calificación", 500);
        }
    }
}
