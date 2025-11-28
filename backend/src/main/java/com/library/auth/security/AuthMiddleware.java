package com.library.auth.security;

import java.util.Map;

import com.library.common.exception.ForbiddenException;
import com.library.common.exception.UnauthorizedException;
import com.sun.net.httpserver.HttpExchange;

public class AuthMiddleware {

    private static final String HEADER_AUTH = "Authorization";
    private static final String PREFIX_BEARER = "Bearer ";

    private final JwtTokenService jwtService;

    public AuthMiddleware(JwtTokenService jwtService) {
        this.jwtService = jwtService;
    }

    public long requireAuth(HttpExchange ex) {
        String token = extractToken(ex);
        return jwtService.validateTokenAndGetUserId(token);
    }

    public long requireRole(HttpExchange ex, long requiredRole) {
        String token = extractToken(ex);

        Map<String, Object> authInfo = jwtService.extractAuthInfo(token);

        long roleId = (long) authInfo.get("roleId");
        long userId = (long) authInfo.get("userId");

        if (roleId != requiredRole) {
            throw new ForbiddenException("Acceso denegado: No tienes los permisos necesarios.");
        }

        return userId;
    }

    public long getRoleFromToken(HttpExchange ex) {
        String token = extractToken(ex);
        Map<String, Object> authInfo = jwtService.extractAuthInfo(token);
        return (long) authInfo.get("roleId");
    }

    private static String extractToken(HttpExchange ex) {
        String auth = ex.getRequestHeaders().getFirst(HEADER_AUTH);

        if (auth == null || !auth.startsWith(PREFIX_BEARER)) {
            throw new UnauthorizedException("Token de autorización requerido o formato inválido.");
        }

        return auth.substring(PREFIX_BEARER.length());
    }
}