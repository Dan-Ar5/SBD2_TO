package com.library.auth.security;

import com.auth0.jwt.JWT;
import com.sun.net.httpserver.HttpExchange;

public class AuthMiddleware {
    public static long requireAuth(HttpExchange ex) {

        String auth = ex.getRequestHeaders().getFirst("Authorization");

        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new RuntimeException("Token requerido");
        }

        String token = auth.substring(7);

        return JWTUtil.validateTokenAndGetUserId(token);
    }

    public static long requireRole(HttpExchange ex, long requiredRole) {

        String auth = ex.getRequestHeaders().getFirst("Authorization");

        if (auth == null || !auth.startsWith("Bearer "))
            throw new RuntimeException("No autorizado");

        String token = auth.substring(7);

        var decoded = JWT.decode(token);
        long role = decoded.getClaim("roleId").asLong();
        long userId = Long.parseLong(decoded.getSubject());

        if (role != requiredRole) {
            throw new RuntimeException("No tienes permisos (solo ADMIN)");
        }

        return userId;
    }

    public static long getRoleFromToken(HttpExchange ex) {

        String auth = ex.getRequestHeaders().getFirst("Authorization");

        if (auth == null || !auth.startsWith("Bearer "))
            throw new RuntimeException("No autorizado");

        String token = auth.substring(7);

        var decoded = JWT.decode(token);
        return decoded.getClaim("roleId").asLong();
    }
}
