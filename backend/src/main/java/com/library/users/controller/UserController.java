package com.library.users.controller;

import java.io.IOException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.library.auth.security.AuthMiddleware;
import com.library.common.dto.PaginationRequest;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;
import com.library.users.dto.ChangeRoleRequest;
import com.library.users.dto.ChangeStatusRequest;
import com.library.users.dto.UserFilterRequest;
import com.library.users.model.Role;
import com.library.users.service.UserService;

public class UserController implements HttpHandler {

    private final UserService userService;
    private final AuthMiddleware authMiddleware;

    public UserController(UserService userService, AuthMiddleware authMiddleware) {
        this.userService = userService;
        this.authMiddleware = authMiddleware;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        long adminId = authMiddleware.requireRole(ex, Role.ADMIN.getRoleId());

        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();
        if (path.equals("/api/users") && "GET".equals(method)) {
            getAllUsers(ex);
        } else if (path.matches("/api/users/\\d+") && "GET".equals(method)) {
            getUserById(ex, extractId(path));
        } else if (path.matches("/api/users/\\d+/role") && "PUT".equals(method)) {
            changeRole(ex, adminId, extractId(path));
        } else if (path.matches("/api/users/\\d+/status") && "PUT".equals(method)) {
            changeStatus(ex, adminId, extractId(path));
        } else {
            JsonUtil.sendError(ex, "Endpoint no encontrado", 404);
        }
    }

    private void getAllUsers(HttpExchange ex) throws IOException {
        UserFilterRequest pageReq = (UserFilterRequest) PaginationRequest.fromQuery(ex.getRequestURI().getQuery());
        var response = userService.getAllUsers(pageReq);
        JsonUtil.sendResponse(ex, ApiResponse.success("Usuarios listados", response, 200));
    }

    private void getUserById(HttpExchange ex, long id) throws IOException {
        var response = userService.getUserById(id);
        JsonUtil.sendResponse(ex, ApiResponse.success("Usuario encontrado", response, 200));
    }

    private void changeRole(HttpExchange ex, long adminId, long targetId) throws IOException {
        var req = JsonUtil.readJson(ex, ChangeRoleRequest.class);
        userService.changeRole(adminId, targetId, req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Rol actualizado correctamente", null, 200));
    }

    private void changeStatus(HttpExchange ex, long adminId, long targetId) throws IOException {
        var req = JsonUtil.readJson(ex, ChangeStatusRequest.class);
        userService.changeStatus(adminId, targetId, req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Estado del usuario actualizado", null, 200));
    }

    private long extractId(String path) {
        String[] parts = path.split("/");
        return Long.parseLong(parts[3]);
    }
}