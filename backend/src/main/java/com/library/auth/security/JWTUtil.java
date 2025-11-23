package com.library.auth.security;

import java.util.Date;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.library.common.config.Config;

public class JWTUtil {
    private static final String SECRET = Config.get("jwt.secret");
    private static final Algorithm algorithm = Algorithm.HMAC256(SECRET);

    private static final long ACCESS_EXP = Long.parseLong(Config.get("jwt.access.expiration"));
    private static final long REFRESH_EXP = Long.parseLong(Config.get("jwt.refresh.expiration"));
    private static final long ACTIVATION_EXP = Long.parseLong(Config.get("jwt.activation.expiration"));
    private static final long RESET_EXP = Long.parseLong(Config.get("jwt.reset.expiration"));

    public static String generateAccessToken(long userId, long roleId) {
        return JWT.create()
                .withSubject(String.valueOf(userId))
                .withClaim("roleId", roleId)
                .withExpiresAt(new Date(System.currentTimeMillis() + ACCESS_EXP))
                .sign(algorithm);
    }

    public static String generateRefreshToken(long userId) {
        return JWT.create()
                .withSubject(String.valueOf(userId))
                .withExpiresAt(new Date(System.currentTimeMillis() + REFRESH_EXP))
                .sign(algorithm);
    }

    public static String generateActivationToken(long userId) {
        return JWT.create()
                .withSubject(String.valueOf(userId))
                .withExpiresAt(new Date(System.currentTimeMillis() + ACTIVATION_EXP))
                .sign(algorithm);
    }

    public static String generatePasswordResetToken(long userId) {
        return JWT.create()
                .withSubject(String.valueOf(userId))
                .withClaim("type", "password_reset")
                .withExpiresAt(new Date(System.currentTimeMillis() + RESET_EXP))
                .sign(algorithm);
    }

    public static long validateTokenAndGetUserId(String token) {
        try {
            return Long.parseLong(JWT.require(algorithm).build().verify(token).getSubject());
        } catch (JWTVerificationException e) {
            throw new RuntimeException("Token inválido o expirado");
        }
    }
}
