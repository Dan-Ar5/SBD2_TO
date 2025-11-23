package com.library.auth.controller;

import java.io.IOException;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.library.auth.dto.activate.ActivateRequest;
import com.library.auth.dto.activate.ResendActivationRequest;
import com.library.auth.dto.authenticated.AuthenticatedUser;
import com.library.auth.dto.login.LoginRequest;
import com.library.auth.dto.login.LoginResponse;
import com.library.auth.dto.password.ChangePasswordRequest;
import com.library.auth.dto.password.ResendResetRequest;
import com.library.auth.dto.password.ResetPasswordConfirmRequest;
import com.library.auth.dto.profile.UpdateProfileRequest;
import com.library.auth.dto.refresh.TokenRefreshRequest;
import com.library.auth.dto.refresh.TokenRefreshResponse;
import com.library.auth.dto.register.RegisterRequest;
import com.library.auth.dto.register.RegisterResponse;
import com.library.auth.service.AuthService;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;

public class AuthController implements HttpHandler {
    private final AuthService service = new AuthService();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            String method = ex.getRequestMethod();

            if (method.equals("POST") && path.equals("/api/auth/register")) {
                register(ex);
                return;
            }

            if (method.equals("POST") && path.equals("/api/auth/activate")) {
                activate(ex);
                return;
            }

            if (method.equals("POST") && path.equals("/api/auth/resend-activation")) {
                resendActivation(ex);
                return;
            }

            if (method.equals("POST") && path.equals("/api/auth/login")) {
                login(ex);
                return;
            }

            if (method.equals("POST") && path.equals("/api/auth/refresh")) {
                refreshToken(ex);
                return;
            }

            if (method.equals("POST") && path.equals("/api/auth/logout")) {
                logout(ex);
                return;
            }

            if ("GET".equals(method) && path.equals("/api/auth/profile")) {
                getProfile(ex);
                return;
            }

            if ("PUT".equals(method) && path.equals("/api/auth/profile")) {
                updateProfile(ex);
                return;
            }

            if ("PUT".equals(method) && path.equals("/api/auth/change-password")) {
                changePassword(ex);
                return;
            }

            if ("POST".equals(method) && path.equals("/api/auth/reset-password")) {
                requestPasswordReset(ex);
                return;
            }

            if ("POST".equals(method) && path.equals("/api/auth/reset-password/confirm")) {
                confirmPasswordReset(ex);
                return;
            }

            JsonUtil.sendError(ex, "Endpoint no encontrado", 404);

        } catch (Exception e) {
            JsonUtil.sendError(ex, e.getMessage(), 400);
        }
    }

    private void register(HttpExchange ex) throws IOException {
        RegisterRequest req = JsonUtil.readJson(ex, RegisterRequest.class);
        RegisterResponse resp = service.register(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Usuario registrado exitosamente", resp, 201));
    }

    private void activate(HttpExchange ex) throws IOException {
        ActivateRequest req = JsonUtil.readJson(ex, ActivateRequest.class);
        service.activate(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Cuenta activada exitosamente", null, 200));
    }

    private void resendActivation(HttpExchange ex) throws IOException {
        ResendActivationRequest req = JsonUtil.readJson(ex, ResendActivationRequest.class);
        service.resendActivation(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Correo de activación reenviado exitosamente", null, 200));
    }

    private void login(HttpExchange ex) throws IOException {
        LoginRequest req = JsonUtil.readJson(ex, LoginRequest.class);
        LoginResponse resp = service.login(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Login exitoso", resp, 200));
    }

    private void refreshToken(HttpExchange ex) throws IOException {
        TokenRefreshRequest req = JsonUtil.readJson(ex, TokenRefreshRequest.class);
        TokenRefreshResponse resp = service.refreshToken(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Token refrescado exitosamente", resp, 201));
    }

    private void logout(HttpExchange ex) throws IOException {
        TokenRefreshRequest req = JsonUtil.readJson(ex, TokenRefreshRequest.class);
        service.logout(req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Logout exitoso", null, 200));
    }

    private void getProfile(HttpExchange ex) throws IOException {
        AuthenticatedUser resp = service.getProfile(ex);
        JsonUtil.sendResponse(ex, ApiResponse.success("Perfil obtenido", resp, 200));
    }

    private void updateProfile(HttpExchange ex) throws IOException {
        UpdateProfileRequest req = JsonUtil.readJson(ex, UpdateProfileRequest.class);
        Object resp = service.updateProfile(ex, req);
        JsonUtil.sendResponse(ex, ApiResponse.success("Perfil actualizado", resp, 200));
    }

    private void changePassword(HttpExchange ex) throws IOException {
        ChangePasswordRequest req = JsonUtil.readJson(ex, ChangePasswordRequest.class);
        service.changePassword(ex, req);
        ex.sendResponseHeaders(204, -1);
        ex.close();
    }

    private void requestPasswordReset(HttpExchange ex) throws IOException {
        ResendResetRequest req = JsonUtil.readJson(ex, ResendResetRequest.class);
        service.requestPasswordReset(req);
        ex.sendResponseHeaders(204, -1);
        ex.close();
    }

    private void confirmPasswordReset(HttpExchange ex) throws IOException {
        ResetPasswordConfirmRequest req = JsonUtil.readJson(ex, ResetPasswordConfirmRequest.class);
        service.confirmPasswordReset(req);
        ex.sendResponseHeaders(204, -1);
        ex.close();
    }
}
