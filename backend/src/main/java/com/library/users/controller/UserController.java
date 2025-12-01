package com.library.users.controller;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.library.auth.security.AuthMiddleware;
import com.library.common.dto.PaginationRequest;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;
import com.library.users.dto.AdminCreateUserRequest;
import com.library.users.dto.ChangeRoleRequest;
import com.library.users.dto.ChangeStatusRequest;
import com.library.users.dto.UserFilterRequest;
import com.library.users.model.Role;
import com.library.users.service.UserService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class UserController implements HttpHandler {

    private final UserService userService;
    private final AuthMiddleware authMiddleware;

    public UserController(UserService userService, AuthMiddleware authMiddleware) {
        this.userService = userService;
        this.authMiddleware = authMiddleware;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();

        if (path.equals("/api/users") && "GET".equals(method)) {
            authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            getAllUsers(ex);
        } else if (path.matches("/api/users/\\d+") && "GET".equals(method)) {
            authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            getUserById(ex, extractId(path));
        } else if (path.matches("/api/users/\\d+/role") && "PUT".equals(method)) {
            long adminId = authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            changeRole(ex, adminId, extractId(path));
        } else if (path.matches("/api/users/\\d+/status") && "PUT".equals(method)) {
            long adminId = authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            changeStatus(ex, adminId, extractId(path));
        } else if (path.matches("/api/users/\\d+/history") && "GET".equals(method)) {
            long requesterId = authMiddleware.requireAuth(ex);
            long roleId = authMiddleware.getRoleFromToken(ex);
            boolean isAdmin = (roleId == Role.ADMIN.getRoleId());
            getHistory(ex, requesterId, extractId(path), isAdmin);
        } else if (path.equals("/api/users") && "POST".equals(method)) {
            authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());
            createUser(ex);
        } else {
            JsonUtil.sendError(ex, "Endpoint no encontrado", 404);
        }
    }

    private void getAllUsers(HttpExchange ex) throws IOException {
        String query = ex.getRequestURI().getQuery();
        UserFilterRequest req = new UserFilterRequest();

        PaginationRequest base = PaginationRequest.fromQuery(query);
        req.page = base.page;
        req.size = base.size;
        req.sortBy = base.sortBy;
        req.sortDir = base.sortDir;

        Map<String, String> params = parseQueryParams(query);
        if (params.containsKey("search"))
            req.search = params.get("search");
        if (params.containsKey("role"))
            req.role = params.get("role");
        if (params.containsKey("enabled"))
            req.enabled = Boolean.parseBoolean(params.get("enabled"));

        var response = userService.getAllUsers(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Usuarios listados", response, 200));
    }

    private void getUserById(HttpExchange ex, long id) throws IOException {
        var response = userService.getUserById(id);
        JsonUtil.sendResponse(ex, ApiResponse.success("Usuario encontrado", response, 200));
    }

    private void changeRole(HttpExchange ex, long adminId, long targetId) throws IOException {
        var req = JsonUtil.readJson(ex, ChangeRoleRequest.class);
        userService.changeRole(adminId, targetId, req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Rol actualizado", null, 200));
    }

    private void createUser(HttpExchange ex) throws IOException {
        var req = JsonUtil.readJson(ex, AdminCreateUserRequest.class);
        userService.createUserByAdmin(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Usuario creado e invitación enviada", null, 201));
    }

    private void changeStatus(HttpExchange ex, long adminId, long targetId) throws IOException {
        var req = JsonUtil.readJson(ex, ChangeStatusRequest.class);
        userService.changeStatus(adminId, targetId, req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Estado actualizado", null, 200));
    }

    private void getHistory(HttpExchange ex, long requesterId, long targetId, boolean isAdmin) throws IOException {
        var response = userService.getUserHistory(requesterId, targetId, isAdmin);
        JsonUtil.sendResponse(ex, ApiResponse.success("Historial obtenido", response, 200));
    }

    private long extractId(String path) {
        String[] parts = path.split("/");
        return Long.parseLong(parts[3]);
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