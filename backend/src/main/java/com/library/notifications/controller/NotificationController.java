package com.library.notifications.controller;

import java.io.IOException;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.library.auth.security.AuthMiddleware;
import com.library.notifications.dto.CreateNotificationRequest;
import com.library.notifications.dto.FilterNotificationRequest;
import com.library.notifications.dto.NotificationResponse;
import com.library.notifications.service.NotificationService;
import com.library.common.dto.PaginatedResponse;
import com.library.common.dto.PaginationRequest;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;
import com.library.users.model.RoleConstants;

public class NotificationController implements HttpHandler {
    private final NotificationService notificationService ;
    private final AuthMiddleware authMiddleware;

    public NotificationController(NotificationService notificationService, AuthMiddleware authMiddleware) {
        this.notificationService = notificationService;
        this.authMiddleware = authMiddleware;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            authMiddleware.requireAuth(ex);
            String path = ex.getRequestURI().getPath();
            String method = ex.getRequestMethod();

            // GET /api/notifications - Obtener todas las notificaciones (admin) o del usuario actual
            if ("GET".equals(method) && path.equals("/api/notifications")) {
                getAllNotifications(ex);
                return;
            }

            // POST /api/notifications - Crear nueva notificación (admin)
            if ("POST".equals(method) && path.equals("/api/notifications")) {
                createNotification(ex);
                return;
            }

            // POST /api/notifications/filter - Filtrar notificaciones
            if ("POST".equals(method) && path.equals("/api/notifications/filter")) {
                filterNotifications(ex);
                return;
            }

            // GET /api/notifications/unread - Obtener notificaciones no leídas del usuario
            if ("GET".equals(method) && path.equals("/api/notifications/unread")) {
                getUnreadNotifications(ex);
                return;
            }

            // GET /api/notifications/count - Obtener conteo de notificaciones no leídas
            if ("GET".equals(method) && path.equals("/api/notifications/count")) {
                getUnreadCount(ex);
                return;
            }

            // GET /api/notifications/general - Obtener notificaciones generales
            if ("GET".equals(method) && path.equals("/api/notifications/general")) {
                getGeneralNotifications(ex);
                return;
            }

            // PUT /api/notifications/{id}/read - Marcar notificación como leída
            if ("PUT".equals(method) && path.startsWith("/api/notifications/") && path.endsWith("/read")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 5) {
                    try {
                        long notificationId = Long.parseLong(pathParts[3]);
                        markAsRead(ex, notificationId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de notificación inválido", 400);
                        return;
                    }
                }
            }

            // PUT /api/notifications/mark-all-read - Marcar todas como leídas para el usuario
            if ("PUT".equals(method) && path.equals("/api/notifications/mark-all-read")) {
                markAllAsRead(ex);
                return;
            }

            // DELETE /api/notifications/{id} - Eliminar notificación (admin)
            if ("DELETE".equals(method) && path.startsWith("/api/notifications/")) {
                String[] pathParts = path.split("/");
                if (pathParts.length == 4) {
                    try {
                        long notificationId = Long.parseLong(pathParts[3]);
                        deleteNotification(ex, notificationId);
                        return;
                    } catch (NumberFormatException e) {
                        JsonUtil.sendError(ex, "ID de notificación inválido", 400);
                        return;
                    }
                }
            }

            JsonUtil.sendError(ex, "Endpoint no encontrado", 404);

        } catch (Exception e) {
            JsonUtil.sendError(ex, e.getMessage(), 400);
        }
    }

    private void getAllNotifications(HttpExchange ex) throws IOException {
        long currentUserId = authMiddleware.requireAuth(ex);
        long currentRole = authMiddleware.getRoleFromToken(ex);
        
        // Si es admin, puede ver todas las notificaciones con paginación
        // Si es usuario normal, solo ve sus propias notificaciones
        if (currentRole == RoleConstants.ADMIN) {
            // Obtener parámetros de paginación básicos
            PaginationRequest paginationRequest = new PaginationRequest();
            // paginationRequest.validate();
            PaginatedResponse<NotificationResponse> response = notificationService.getAllNotifications(paginationRequest);
            JsonUtil.sendResponse(ex, ApiResponse.success("Todas las notificaciones", response, 200));
        } else {
            // Usuario normal solo ve sus notificaciones
            List<NotificationResponse> notifications = notificationService.getUserNotifications(currentUserId);
            JsonUtil.sendResponse(ex, ApiResponse.success("Tus notificaciones", notifications, 200));
        }
    }

    private void createNotification(HttpExchange ex) throws IOException {
        // Solo admins pueden crear notificaciones
        authMiddleware.requireRole(ex, RoleConstants.ADMIN);

        CreateNotificationRequest request = JsonUtil.readJson(ex, CreateNotificationRequest.class);
        
        // Validaciones
        if (request.type == null || request.type.trim().isEmpty()) {
            JsonUtil.sendError(ex, "El tipo de notificación es requerido", 400);
            return;
        }
        
        if (request.title == null || request.title.trim().isEmpty()) {
            JsonUtil.sendError(ex, "El título es requerido", 400);
            return;
        }
        
        if (request.message == null || request.message.trim().isEmpty()) {
            JsonUtil.sendError(ex, "El mensaje es requerido", 400);
            return;
        }

        notificationService.createNotification(request);
        JsonUtil.sendResponse(ex, ApiResponse.success("Notificación creada exitosamente", null, 201));
    }

    private void filterNotifications(HttpExchange ex) throws IOException {
        FilterNotificationRequest request = JsonUtil.readJson(ex, FilterNotificationRequest.class);
        
        long currentUserId = authMiddleware.requireAuth(ex);
        long currentRole = authMiddleware.getRoleFromToken(ex);
        
        // Si no es admin, solo puede filtrar sus propias notificaciones
        if (currentRole != RoleConstants.ADMIN) {
            request.userId = currentUserId;
        }
        
        List<NotificationResponse> notifications = notificationService.filterNotifications(request);
        JsonUtil.sendResponse(ex, ApiResponse.success("Notificaciones filtradas", notifications, 200));
    }

    private void getUnreadNotifications(HttpExchange ex) throws IOException {
        long currentUserId = authMiddleware.requireAuth(ex);
        List<NotificationResponse> notifications = notificationService.getUnreadNotifications(currentUserId);
        JsonUtil.sendResponse(ex, ApiResponse.success("Notificaciones no leídas", notifications, 200));
    }

    private void getUnreadCount(HttpExchange ex) throws IOException {
        long currentUserId = authMiddleware.requireAuth(ex);
        long count = notificationService.getUnreadCount(currentUserId);
        JsonUtil.sendResponse(ex, ApiResponse.success("Conteo de no leídas", count, 200));
    }

    private void getGeneralNotifications(HttpExchange ex) throws IOException {
        List<NotificationResponse> notifications = notificationService.getGeneralNotifications();
        JsonUtil.sendResponse(ex, ApiResponse.success("Notificaciones generales", notifications, 200));
    }

    private void markAsRead(HttpExchange ex, long notificationId) throws IOException {
        // Verificar que la notificación pertenece al usuario actual (excepto admin)
        //long currentUserId = AuthMiddleware.requireAuth(ex);
        //long currentRole = AuthMiddleware.getRoleFromToken(ex);
        
        // Agregar verificación de pertenencia de la notificación si no es admin
        // Por ahora, permitir marcar como leída
        
        notificationService.markAsRead(notificationId);
        JsonUtil.sendResponse(ex, ApiResponse.success("Notificación marcada como leída", null, 200));
    }

    private void markAllAsRead(HttpExchange ex) throws IOException {
        long currentUserId = authMiddleware.requireAuth(ex);
        notificationService.markAllAsReadForUser(currentUserId);
        JsonUtil.sendResponse(ex, ApiResponse.success("Todas las notificaciones marcadas como leídas", null, 200));
    }

    private void deleteNotification(HttpExchange ex, long notificationId) throws IOException {
        // Solo admins pueden eliminar notificaciones
        authMiddleware.requireRole(ex, RoleConstants.ADMIN);
        
        notificationService.deleteNotification(notificationId);
        JsonUtil.sendResponse(ex, ApiResponse.success("Notificación eliminada exitosamente", null, 200));
    }
}