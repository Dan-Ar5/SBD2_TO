package com.library.auth.controller;

import java.io.IOException;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.library.auth.dto.activate.ActivateRequest;
import com.library.auth.dto.activate.ResendActivationRequest;
import com.library.auth.dto.login.LoginRequest;
import com.library.auth.dto.password.ChangePasswordRequest;
import com.library.auth.dto.password.ResendResetRequest;
import com.library.auth.dto.password.ResetPasswordConfirmRequest;
import com.library.auth.dto.profile.UpdateProfileRequest;
import com.library.auth.dto.refresh.TokenRefreshRequest;
import com.library.auth.dto.register.RegisterRequest;
import com.library.auth.service.AuthService;
import com.library.auth.security.AuthMiddleware;
import com.library.common.exception.ResourceNotFoundException;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;

public class AuthController implements HttpHandler {

    private final AuthService service;
    private final AuthMiddleware authMiddleware;

    public AuthController(AuthService service, AuthMiddleware authMiddleware) {
        this.service = service;
        this.authMiddleware = authMiddleware;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();

        if (path.equals("/api/auth/register") && "POST".equals(method)) {
            register(ex);
        } else if (path.equals("/api/auth/login") && "POST".equals(method)) {
            login(ex);
        } else if (path.equals("/api/auth/activate") && "POST".equals(method)) {
            activate(ex);
        } else if (path.equals("/api/auth/resend-activation") && "POST".equals(method)) {
            resendActivation(ex);
        } else if (path.equals("/api/auth/refresh") && "POST".equals(method)) {
            refreshToken(ex);
        } else if (path.equals("/api/auth/logout") && "POST".equals(method)) {
            logout(ex);
        } else if (path.equals("/api/auth/profile")) {
            switch (method) {
                case "GET" -> getProfile(ex);
                case "PUT" -> updateProfile(ex);
                default -> JsonUtil.sendError(ex, "Método no permitido", 405);
            }
        } else if (path.equals("/api/auth/change-password") && "PUT".equals(method)) {
            changePassword(ex);
        } else if (path.equals("/api/auth/reset-password") && "POST".equals(method)) {
            requestPasswordReset(ex);
        } else if (path.equals("/api/auth/reset-password/confirm") && "POST".equals(method)) {
            confirmPasswordReset(ex);
        } else {
            throw new ResourceNotFoundException("Endpoint no encontrado: " + method + " " + path);
        }
    }

    private void register(HttpExchange ex) throws IOException {
        var req = JsonUtil.readJson(ex, RegisterRequest.class);
        var resp = service.register(req);
        JsonUtil.sendResponse(ex,
                ApiResponse.success("Usuario registrado exitosamente. Verifique su correo.", resp, 201));
    }

    private void login(HttpExchange ex) throws IOException {
        var req = JsonUtil.readJson(ex, LoginRequest.class);
        var resp = service.login(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Login exitoso", resp, 200));
    }

    private void activate(HttpExchange ex) throws IOException {
        var req = JsonUtil.readJson(ex, ActivateRequest.class);
        service.activate(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Cuenta activada exitosamente", null, 200));
    }

    private void resendActivation(HttpExchange ex) throws IOException {
        var req = JsonUtil.readJson(ex, ResendActivationRequest.class);
        service.resendActivation(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Correo reenviado", null, 200));
    }

    private void refreshToken(HttpExchange ex) throws IOException {
        var req = JsonUtil.readJson(ex, TokenRefreshRequest.class);
        var resp = service.refreshToken(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Token refrescado", resp, 200));
    }

    private void logout(HttpExchange ex) throws IOException {
        var req = JsonUtil.readJson(ex, TokenRefreshRequest.class);
        service.logout(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Sesión cerrada", null, 200));
    }

    private void getProfile(HttpExchange ex) throws IOException {
        long userId = authMiddleware.requireAuth(ex);

        var resp = service.getProfile(userId);

        JsonUtil.sendResponse(ex, ApiResponse.success("Perfil de usuario", resp, 200));
    }

    private void updateProfile(HttpExchange ex) throws IOException {
        long userId = authMiddleware.requireAuth(ex);

        var req = JsonUtil.readJson(ex, UpdateProfileRequest.class);
        var resp = service.updateProfile(userId, req);

        JsonUtil.sendResponse(ex, ApiResponse.success("Perfil actualizado", resp, 200));
    }

    private void changePassword(HttpExchange ex) throws IOException {
        long userId = authMiddleware.requireAuth(ex);

        var req = JsonUtil.readJson(ex, ChangePasswordRequest.class);
        service.changePassword(userId, req);

        JsonUtil.sendResponse(ex, ApiResponse.success("Contraseña actualizada", null, 200));
    }

    private void requestPasswordReset(HttpExchange ex) throws IOException {
        var req = JsonUtil.readJson(ex, ResendResetRequest.class);
        service.requestPasswordReset(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Si el correo existe, se ha enviado un enlace.", null, 200));
    }

    private void confirmPasswordReset(HttpExchange ex) throws IOException {
        var req = JsonUtil.readJson(ex, ResetPasswordConfirmRequest.class);
        service.confirmPasswordReset(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Contraseña restablecida exitosamente", null, 200));
    }
}